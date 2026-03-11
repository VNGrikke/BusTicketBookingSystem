package com.ra.base_spring_boot.model.entity;


import com.ra.base_spring_boot.model.BaseObject;
import com.ra.base_spring_boot.model.enums.NewsStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "station_news",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_stationnews_station_slug", columnNames = {"station_id","slug"}))
@Getter
@Setter
@NoArgsConstructor
public class StationNews extends BaseObject {

    @ManyToOne(optional = false)
    @JoinColumn(name = "station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_stationnews_station"))
    private Station station;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String slug;

    @Lob
    private String summary;

    @Lob
    @Column(columnDefinition = "text")
    private String content;

    @Column(name = "cover_image_url")
    private String coverImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NewsStatus status;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
