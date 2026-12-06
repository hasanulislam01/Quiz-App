package com.example.quiz.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "sub_category",
        uniqueConstraints = @UniqueConstraint(name = "uq_sub_category", columnNames = {"category_id", "name"}))
@Getter
@Setter @NoArgsConstructor
public class SubCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;
}
