package ma.inpt.mlregistry.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    public static final String METRIC_PATTERN = "accuracy|f1|auc|rmse|mae";

    @Id
    private String id;

    @NotNull
    @Pattern(regexp = METRIC_PATTERN)
    @Column(nullable = false, length = 20)
    private String metric;

    @NotNull
    @Column(name = "metric_value", nullable = false)
    private Double value;

    @Size(min = 2, max = 100)
    @Column(length = 100)
    private String datasetName;

    @Size(min = 2, max = 500)
    @Column(length = 500)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private MlModel model;

    @Column(nullable = false)
    private Instant publishDate;

    @PrePersist
    public void initialize() {
        if (id == null) id = UUID.randomUUID().toString();
        if (publishDate == null) publishDate = Instant.now();
    }

    // Null and unknown metrics are handled by the individual field constraints.
    public static boolean isValidValue(String metric, Double value) {
        if (value == null || metric == null) return true;
        if (!Double.isFinite(value)) return false;
        return switch (metric) {
            case "accuracy", "f1", "auc" -> value >= 0 && value <= 1;
            case "rmse", "mae" -> value >= 0;
            default -> true;
        };
    }

    @AssertTrue(message = "Value is outside the allowed range for the metric")
    public boolean isValueValid() { return isValidValue(metric, value); }

    public String getId() { return id; }
    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }
    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public MlModel getModel() { return model; }
    public void setModel(MlModel model) { this.model = model; }
    public Instant getPublishDate() { return publishDate; }
}
