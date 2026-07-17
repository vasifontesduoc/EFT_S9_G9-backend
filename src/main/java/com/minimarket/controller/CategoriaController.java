package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Categorías", description = "Endpoints para la gestión de categorías del sistema.")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

        @Autowired
        private CategoriaService categoriaService;

        @Operation(operationId = "listarCategorias", summary = "Listar categorías", description = "Obtiene todas las categorías registradas en el sistema.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Categoria.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Categoria>> listarCategorias() {

                List<EntityModel<Categoria>> categorias = categoriaService.findAll()
                                .stream()
                                .map(categoria -> EntityModel.of(categoria,
                                                linkTo(methodOn(CategoriaController.class)
                                                                .obtenerCategoriaPorId(categoria.getId()))
                                                                .withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                categorias,
                                linkTo(methodOn(CategoriaController.class)
                                                .listarCategorias()).withSelfRel());
        }

        @Operation(operationId = "obtenerCategoriaPorId", summary = "Buscar categoría por ID", description = "Obtiene una categoría según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Categoría encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Categoria.class))),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaPorId(

                        @Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id) {

                Categoria categoria = categoriaService.findById(id);

                EntityModel<Categoria> recurso = EntityModel.of(categoria);

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .obtenerCategoriaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .listarCategorias())
                                                .withRel("categorias"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "crearCategoria", summary = "Crear categoría", description = "Registra una nueva categoría en el sistema.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Categoría creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Categoria.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Categoria>> guardarCategoria(

                        @Valid @RequestBody Categoria categoria) {

                Categoria nueva = categoriaService.save(categoria);

                EntityModel<Categoria> recurso = EntityModel.of(nueva);

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .obtenerCategoriaPorId(nueva.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .listarCategorias())
                                                .withRel("categorias"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarCategoria", summary = "Actualizar categoría", description = "Actualiza una categoría existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Categoría actualizada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Categoria.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Categoria>> actualizarCategoria(

                        @Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Categoria categoria) {

                categoriaService.findById(id);

                categoria.setId(id);

                Categoria actualizada = categoriaService.save(categoria);

                EntityModel<Categoria> recurso = EntityModel.of(actualizada);

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .obtenerCategoriaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(CategoriaController.class)
                                                .listarCategorias())
                                                .withRel("categorias"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarCategoria", summary = "Eliminar categoría", description = "Elimina una categoría del sistema.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Categoría eliminada correctamente"),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarCategoria(

                        @Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id) {

                categoriaService.findById(id);

                categoriaService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}