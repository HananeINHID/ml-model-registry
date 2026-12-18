
package ma.inpt.mlregistry.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import ma.inpt.mlregistry.service.TagService;

@RestController
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // GET /tags
    @GetMapping
    public List<String> getTags() {
        return tagService.getAllTags();
    }
}
