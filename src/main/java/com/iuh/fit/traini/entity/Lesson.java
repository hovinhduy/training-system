package com.iuh.fit.traini.entity;

import com.iuh.fit.traini.enums.ContentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lessons")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    @NotBlank
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private ContentType type;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "video_url", length = 255)
    private String videoUrl;

    @Column(name = "duration_in_seconds")
    private Integer durationInSeconds;

    @Column(name = "is_public")
    @Builder.Default
    private Boolean isPublic = false;

    @Column(name = "allow_download")
    @Builder.Default
    private Boolean allowDownload = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    @NotNull
    private Module module;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", unique = true)
    private Quiz quiz;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;
}
