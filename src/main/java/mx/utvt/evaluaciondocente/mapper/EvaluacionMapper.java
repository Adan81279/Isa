package mx.utvt.evaluaciondocente.mapper;

import mx.utvt.evaluaciondocente.config.MapStructConfig;
import mx.utvt.evaluaciondocente.dto.EvaluacionResponseDTO;
import mx.utvt.evaluaciondocente.dto.RespuestaDTO;
import mx.utvt.evaluaciondocente.entity.Evaluacion;
import mx.utvt.evaluaciondocente.entity.RespuestaEvaluacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        // Usamos EstudianteMapper y DocenteMapper para los objetos anidados
        uses = {EstudianteMapper.class, DocenteMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface EvaluacionMapper {

    // Entity → ResponseDTO
    // Mapeamos campos anidados con notación punto
    @Mapping(target = "estudiante",    source = "estudiante")
    @Mapping(target = "docente",       source = "docente")
    @Mapping(target = "tituloCuestionario", source = "cuestionario.titulo")
    @Mapping(target = "respuestas",    source = "respuestas")
    // 'porcentaje' se calcula en el Service, no viene directo de la entidad
    @Mapping(target = "porcentaje",    ignore = true)
    EvaluacionResponseDTO toResponseDTO(Evaluacion entity);

    // Lista de entidades → lista de ResponseDTOs
    List<EvaluacionResponseDTO> toResponseDTOList(List<Evaluacion> entities);

    // RespuestaEvaluacion Entity → RespuestaDTO
    // 'preguntaId' viene del objeto anidado pregunta.id
    @Mapping(target = "preguntaId", source = "pregunta.id")
    RespuestaDTO respuestaToDTO(RespuestaEvaluacion respuesta);

    // Lista de respuestas Entity → lista de RespuestaDTO
    List<RespuestaDTO> respuestasToDTOList(List<RespuestaEvaluacion> respuestas);
}
