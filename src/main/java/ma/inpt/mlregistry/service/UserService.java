package ma.inpt.mlregistry.service;

import java.util.Locale;

import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.Location;
import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.exception.ResourceNotFoundException;
import ma.inpt.mlregistry.exception.UserConflictException;
import ma.inpt.mlregistry.repository.ModelRepository;
import ma.inpt.mlregistry.repository.EvaluationRepository;
import ma.inpt.mlregistry.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ModelRepository modelRepository;
    private final EvaluationRepository evaluationRepository;

    public UserService(UserRepository userRepository, ModelRepository modelRepository,
                       EvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserPreviewDTO> getUsers(int page, int limit) {
        PageRequest request = PageRequest.of(page - 1, limit,
                Sort.by(Sort.Order.desc("registerDate"), Sort.Order.desc("id")));
        Page<User> result = userRepository.findAll(request);
        return new PageResponse<>(result.getContent().stream().map(this::toPreview).toList(),
                result.getTotalElements(), page, limit);
    }

    @Transactional(readOnly = true)
    public UserFullDto getUser(String id) {
        return toFull(findUser(id));
    }

    @Transactional
    public UserFullDto createUser(UserCreateDto dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw duplicateEmail();
        }
        User user = new User();
        user.setTitle(dto.title());
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(email);
        user.setPicture(dto.picture());
        user.setLocation(toLocation(dto.location()));
        try {
            // Flush pour détecter aussi un doublon créé simultanément.
            return toFull(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            String message = ex.getMostSpecificCause().getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("uk_users_email")) {
                throw duplicateEmail();
            }
            throw ex;
        }
    }

    @Transactional
    public UserFullDto updateUser(String id, UserUpdateDto dto) {
        User user = findUser(id);
        if (dto.title() != null) user.setTitle(dto.title());
        if (dto.firstName() != null) user.setFirstName(dto.firstName());
        if (dto.lastName() != null) user.setLastName(dto.lastName());
        if (dto.picture() != null) user.setPicture(dto.picture());
        if (dto.location() != null) user.setLocation(toLocation(dto.location()));
        return toFull(user);
    }

    @Transactional
    public String deleteUser(String id) {
        User user = findUser(id);
        // Préserver les modèles du binôme B : refuser la suppression d'un propriétaire.
        if (modelRepository.exists((root, query, cb) -> cb.equal(root.get("owner").get("id"), id))) {
            throw new UserConflictException("USER_HAS_DEPENDENCIES", "User owns one or more models");
        }
        if (evaluationRepository.existsByAuthor_Id(id)) {
            throw new UserConflictException("USER_HAS_DEPENDENCIES", "User has published evaluations");
        }
        try {
            userRepository.delete(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new UserConflictException("USER_HAS_DEPENDENCIES", "User is still referenced");
        }
        return id;
    }

    private User findUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserConflictException duplicateEmail() {
        return new UserConflictException("EMAIL_ALREADY_EXISTS", "Email already exists");
    }

    private UserPreviewDTO toPreview(User user) {
        return new UserPreviewDTO(user.getId(), user.getTitle(), user.getFirstName(),
                user.getLastName(), user.getPicture());
    }

    private UserFullDto toFull(User user) {
        Location location = user.getLocation();
        LocationDto address = location == null ? null : new LocationDto(location.getStreet(),
                location.getCity(), location.getState(), location.getCountry(), location.getTimezone());
        return new UserFullDto(user.getId(), user.getTitle(), user.getFirstName(), user.getLastName(),
                user.getEmail(), user.getPicture(), address, user.getRegisterDate());
    }

    private Location toLocation(LocationDto dto) {
        Location location = new Location();
        location.setStreet(dto.street());
        location.setCity(dto.city());
        location.setState(dto.state());
        location.setCountry(dto.country());
        location.setTimezone(dto.timezone());
        return location;
    }
}
