package com.example.road_complaint_cms.config;

import org.hibernate.boot.model.relational.Namespace;
import org.hibernate.boot.model.relational.Sequence;
import org.hibernate.mapping.Table;
import org.hibernate.tool.schema.spi.SchemaFilter;
import org.hibernate.tool.schema.spi.SchemaFilterProvider;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CmsSchemaFilterProvider implements SchemaFilterProvider {
    static final Set<String> CMS_OWNED_TABLES = Set.of(
            "admin_invitations",
            "complaint_assignments",
            "complaint_assignment_history",
            "complaint_status_histories"
    );

    static final Set<String> SHARED_EXTENDED_TABLES = Set.of(
            "users",
            "roles",
            "email_verification_otps",
            "password_reset_otps"
    );

    private static final SchemaFilter CMS_OWNED_ONLY = tableFilter(CMS_OWNED_TABLES);

    private static final SchemaFilter CMS_OWNED_AND_EXTENDED = tableFilter(
            union(CMS_OWNED_TABLES, SHARED_EXTENDED_TABLES)
    );

    private static Set<String> union(Set<String> first, Set<String> second) {
        Set<String> all = new HashSet<>(first);
        all.addAll(second);
        return Set.copyOf(all);
    }

    private static SchemaFilter tableFilter(Set<String> tables) {
        return new SchemaFilter() {
            @Override
            public boolean includeNamespace(Namespace namespace) {
                return true;
            }

            @Override
            public boolean includeTable(Table table) {
                return tables.contains(table.getName().toLowerCase(Locale.ROOT));
            }

            @Override
            public boolean includeSequence(Sequence sequence) {
                return false;
            }
        };
    }

    @Override
    public SchemaFilter getCreateFilter() {
        return CMS_OWNED_ONLY;
    }

    @Override
    public SchemaFilter getDropFilter() {
        return CMS_OWNED_ONLY;
    }

    @Override
    public SchemaFilter getTruncatorFilter() {
        return CMS_OWNED_ONLY;
    }

    @Override
    public SchemaFilter getMigrateFilter() {
        return CMS_OWNED_AND_EXTENDED;
    }

    @Override
    public SchemaFilter getValidateFilter() {
        return SchemaFilter.ALL;
    }
}
