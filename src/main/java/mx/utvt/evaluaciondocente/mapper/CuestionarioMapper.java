package mx.utvt.evaluaciondocente.mapper;

import mx.utvt.evaluaciondocente.config.MapStructConfig;
import mx.utvt.evaluaciondocente.dto.CuestionarioRequestDTO;
import mx.utvt.evaluaciondocente.dto.CuestionarioResponseDTO;
import mx.utvt.evaluaciondocente.entity.Cuestionario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        // Le decimos a MapStruct que use PreguntaMapper para mapear
        // la lista de preguntas dentro del cuestionario
        uses = {PreguntaMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CuestionarioMapper {

    // RequestDTO → Entity
    // 'fechaCreacion' y 'activo' se manejan en @PrePersist de la entidad
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    // Las preguntas dentro del DTO se mapean con PreguntaMapper automáticamente
    @Mapping(target = "preguntas", ignore = true)
    Cuestionario toEntity(CuestionarioRequestDTO dto);

    // Entity → ResponseDTO
    // MapStruct usa PreguntaMapper para convertir la lista de preguntas
    CuestionarioResponseDTO toResponseDTO(Cuestionario entity);

    // Lista de entidades → lista de ResponseDTOs
    List<CuestionarioResponseDTO> toResponseDTOList(List<Cuestionario> entities);

    // Actualizar entidad existente desde DTO (para PUT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    @Mapping(target = "preguntas", ignore = true)
    void updateEntityFromDTO(CuestionarioRequestDTO dto, @MappingTarget Cuestionario entity);
}