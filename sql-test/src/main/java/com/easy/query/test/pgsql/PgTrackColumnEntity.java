package com.easy.query.test.pgsql;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.easy.query.test.pgsql.proxy.PgTrackColumnEntityProxy;
import lombok.Data;

@Data
@Table("pg_track_column")
@EntityProxy
public class PgTrackColumnEntity implements ProxyEntityAvailable<PgTrackColumnEntity, PgTrackColumnEntityProxy> {
    @Column(primaryKey = true)
    private String id;
    private String name;
    private Integer age;
    private String address;
}
