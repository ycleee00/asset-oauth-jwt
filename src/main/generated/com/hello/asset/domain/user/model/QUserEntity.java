package com.hello.asset.domain.user.model;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserEntity is a Querydsl query type for UserEntity
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserEntity extends EntityPathBase<UserEntity> {

    private static final long serialVersionUID = 1045721171L;

    public static final QUserEntity userEntity = new QUserEntity("userEntity");

    public final com.hello.asset.global.common.audit.model.QBaseEntity _super = new com.hello.asset.global.common.audit.model.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdDate = _super.createdDate;

    //inherited
    public final StringPath createdEno = _super.createdEno;

    public final StringPath email = createString("email");

    public final StringPath eno = createString("eno");

    public final NumberPath<Long> idx = createNumber("idx", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> modifiedDate = _super.modifiedDate;

    //inherited
    public final StringPath modifiedEno = _super.modifiedEno;

    public final StringPath name = createString("name");

    public final ListPath<RoleType, EnumPath<RoleType>> roles = this.<RoleType, EnumPath<RoleType>>createList("roles", RoleType.class, EnumPath.class, PathInits.DIRECT2);

    public final StringPath subjectId = createString("subjectId");

    public QUserEntity(String variable) {
        super(UserEntity.class, forVariable(variable));
    }

    public QUserEntity(Path<? extends UserEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QUserEntity(PathMetadata metadata) {
        super(UserEntity.class, metadata);
    }

}

