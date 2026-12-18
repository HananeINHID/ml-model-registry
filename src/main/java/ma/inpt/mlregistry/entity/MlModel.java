
package ma.inpt.mlregistry.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "models")
public class MlModel {

    @Id
    private String id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 20)
    private String framework;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false, length = 200)
    private String artifactUrl;

    @Column(nullable = false)
    private int downloads = 0;

    @Column(nullable = false)
    private Instant publishDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToMany
    @JoinTable(
        name = "model_tags",
        joinColumns = @JoinColumn(name = "model_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id"),
        uniqueConstraints = @UniqueConstraint(
            columnNames = {"model_id", "tag_id"}
        )
    )
    private Set<Tag> tags = new HashSet<>();

    public MlModel() {}

    @PrePersist
    public void initialize() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (publishDate == null) {
            publishDate = Instant.now();
        }
        if (downloads < 0) {
            downloads = 0;
        }
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getFramework() { return framework; }
    public void setFramework(String framework) {
        this.framework = framework;
    }

    public String getVersion() { return version; }
    public void setVersion(String version) {
        this.version = version;
    }

    public String getArtifactUrl() { return artifactUrl; }
    public void setArtifactUrl(String artifactUrl) {
        this.artifactUrl = artifactUrl;
    }

    public int getDownloads() { return downloads; }
    public void setDownloads(int downloads) {
        this.downloads = downloads;
    }

    public Instant getPublishDate() { return publishDate; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }
}
