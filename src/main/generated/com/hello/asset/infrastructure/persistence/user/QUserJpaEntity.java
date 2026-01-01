package com.hello.asset.infrastructure.persistence.user;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserJpaEntity is a Querydsl query type for UserJpaEntity
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserJpaEntity extends EntityPathBase<UserJpaEntity> {

    private static final long serialVersionUID = -1472434013L;

    public static final QUserJpaEntity userJpaEntity = new QUserJpaEntity("userJpaEntity");

    public final com.hello.asset.infrastructure.persistence.common.QBaseEntity _super = new com.hello.asset.infrastructure.persistence.common.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdDate = _super.createdDate;

    //inherited
    public final StringPath createdEno = _super.createdEno;

    public final StringPath email = createString("email");

    public final SimplePath<com.hello.asset.domain.user.model.vo.Eno> eno = createSimple("eno", com.hello.asset.domain.user.model.vo.Eno.class);

    public final NumberPath<Long> idx = createNumber("idx", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> modifiedDate = _super.modifiedDate;

    //inherited
    public final StringPath modifiedEno = _super.modifiedEno;

    public final StringPath name = createString("name");

    public final ListPath<com.hello.asset.domain.user.model.RoleType, EnumPath<com.hello.asset.domain.user.model.RoleType>> roles = this.<com.hello.asset.domain.user.model.RoleType, EnumPath<com.hello.asset.domain.user.model.RoleType>>createList("roles", com.hello.asset.domain.user.model.RoleType.class, EnumPath.class, PathInits.DIRECT2);

    public final SimplePath<com.hello.asset.domain.user.model.vo.SubjectId> subjectId = createSimple("subjectId", com.hello.asset.domain.user.model.vo.SubjectId.class);

    public QUserJpaEntity(String variable) {
        super(UserJpaEntity.class, forVariable(variable));
    }

    public QUserJpaEntity(Path<? extends UserJpaEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QUserJpaEntity(PathMetadata metadata) {
        super(UserJpaEntity.class, metadata);
    }

}

