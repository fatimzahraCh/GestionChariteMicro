package com.ecom.userservice.service;

import com.ecom.userservice.dto.CreateUserDto;
import com.ecom.userservice.dto.UserDto;
import com.ecom.userservice.entity.User;
import com.ecom.userservice.exception.DuplicateResourceException;
import com.ecom.userservice.exception.ResourceNotFoundException;
import com.ecom.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll(Integer etat) {
        List<User> users = (etat != null)
                ? userRepository.findByEtat(etat)
                : userRepository.findAll();
        return users.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        User user = getUserOrThrow(id);
        return toDto(user);
    }

    public UserDto create(CreateUserDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Un utilisateur avec cet email existe déjà : " + normalizedEmail);
        }

        User user = new User();
        user.setName(dto.getName().trim());
        user.setEmail(normalizedEmail);
        user.setEtat(dto.getEtat() != null ? dto.getEtat() : 1);

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto update(Long id, CreateUserDto dto) {
        User user = getUserOrThrow(id);
        String normalizedEmail = dto.getEmail().trim().toLowerCase();

        userRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Un autre utilisateur utilise déjà cet email : " + normalizedEmail);
                });

        user.setName(dto.getName().trim());
        user.setEmail(normalizedEmail);
        if (dto.getEtat() != null) {
            user.setEtat(dto.getEtat());
        }

        User updated = userRepository.save(user);
        return toDto(updated);
    }

    public UserDto updateEtat(Long id, Integer etat) {
        if (etat == null || (etat != 0 && etat != 1)) {
            throw new IllegalArgumentException("L'état doit être égal à 0 (suspendu) ou 1 (actif)");
        }
        User user = getUserOrThrow(id);
        user.setEtat(etat);
        return toDto(userRepository.save(user));
    }

    public void delete(Long id) {
        User user = getUserOrThrow(id);
        userRepository.delete(user);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'id : " + id));
    }

    private UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getEtat()
        );
    }
}