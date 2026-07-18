package com.axog.crm.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "statedistricts")
@Getter
@Setter
public class StateDistrict {

    @Id
    private Long id;

    @Column(name = "state_name")
    private String stateName;

    @Column(name = "district_name")
    private String districtName;

    @Column(name = "state_id")
    private Long stateId;
}
