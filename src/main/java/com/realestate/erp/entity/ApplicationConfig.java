package com.realestate.erp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Runtime configuration — avoids hardcoding GST, currency, SMTP, OTP, etc.
 * company_id null => global/system default; otherwise tenant override.
 */
@Getter
@Setter
@Entity
@Table(name = "application_config")
public class ApplicationConfig extends BaseEntity {

    @Column(name = "config_key", nullable = false, length = 100)
    private String configKey;

    @Column(name = "config_value", nullable = false, length = 2000)
    private String configValue;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "value_type", nullable = false, length = 30)
    private String valueType = "STRING";

    @Column(name = "editable", nullable = false)
    private boolean editable = true;
}
