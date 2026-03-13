package mx.utvt.evaluaciondocente.mapper;

import mx.utvt.evaluaciondocente.config.MapStructConfig;
import mx.utvt.evaluaciondocente.dto.PreguntaRequestDTO;
import mx.utvt.evaluaciondocente.dto.PreguntaResponseDTO;
import mx.utvt.evaluaciondocente.entity.Pregunta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PreguntaMapper {

    // RequestDTO → Entity
    // Ignoramos 'cuestionario' porque se asigna manualmente en el Service
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cuestionario", ignore = true)
    @Mapping(target = "respuestas", ignore = true)
    Pregunta toEntity(PreguntaRequestDTO dto);

    // Entity → ResponseDTO
    PreguntaResponseDTO toResponseDTO(Pregunta entity);

    // Lista de entidades → lista de ResponseDTOs
    List<PreguntaResponseDTO> toResponseDTOList(List<Pregunta> entities);

    // Actualizar entidad desde DTO (para PUT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cuestionario", ignore = true)
    @Mapping(target = "respuestas", ignore = true)
    void updateEntityFromDTO(PreguntaRequestDTO dto, @MappingTarget Pregunta entity);
}