package com.easy.query.test.mysql8.entity;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.easy.query.test.mysql8.entity.proxy.M8DiffProxy;
import lombok.Data;

@Data
@Table("m8_diff")
@EntityProxy
public class M8Diff implements ProxyEntityAvailable<M8Diff, M8DiffProxy> {
    @Column(primaryKey = true)
    private String id;
    private String name;
    private Integer age;
}
