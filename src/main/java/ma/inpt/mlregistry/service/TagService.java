package ma.inpt.mlregistry.service;

import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.inpt.mlregistry.entity.Tag;
import ma.inpt.mlregistry.repository.TagRepository;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<String> getAllTags() {
        TreeMap<String, String> unique = new TreeMap<>();
        tagRepository.findAll().forEach(tag -> {
            String name = tag.getName().trim();
            unique.putIfAbsent(name.toLowerCase(Locale.ROOT), name.toLowerCase(Locale.ROOT));
        });
        return List.copyOf(unique.values());
    }

    @Transactional
    public Tag getOrCreateTag(String name) {

        String normalized = name.trim().toLowerCase(Locale.ROOT);

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Tag cannot be empty");
        }

        return tagRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() ->
                    tagRepository.save(new Tag(normalized))
                );
    }
}
