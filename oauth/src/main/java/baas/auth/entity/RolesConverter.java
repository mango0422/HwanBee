package baas.auth.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Converter
public class RolesConverter implements AttributeConverter<Set<Role>, String> {

    private static final String SEP = ",";

    @Override
    public String convertToDatabaseColumn(Set<Role> attribute) {
        return attribute == null ? null :
                attribute.stream().map(Role::name).sorted()
                        .collect(Collectors.joining(SEP));
    }

    @Override
    public Set<Role> convertToEntityAttribute(String dbData) {
        return dbData == null || dbData.isBlank() ? Set.of() :
                Arrays.stream(dbData.split(SEP))
                        .map(String::trim)
                        .map(Role::valueOf)
                        .collect(Collectors.toSet());
    }
}
