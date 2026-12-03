package com.garmentqc.system.model;

import com.garmentqc.system.enums.AccessoryStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inline_accessories", uniqueConstraints = {
        @UniqueConstraint(name = "uk_inline_inspection_accessory", columnNames = { "inline_inspection_id",
                "accessory_id" })
})
@Getter
@Setter
@NoArgsConstructor
public class InlineAccessory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inline_inspection_id", nullable = false)
    private InlineInspection inlineInspection;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "accessory_id", nullable = false)
    private Accessory accessory;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private AccessoryStatus status;
}