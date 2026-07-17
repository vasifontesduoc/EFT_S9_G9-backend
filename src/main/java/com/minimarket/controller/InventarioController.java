package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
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

@Tag(name = "Inventario", description = "Endpoints para la gestión de movimientos de inventario.")
@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

        @Autowired
        private InventarioService inventarioService;

        @Operation(operationId = "listarMovimientosInventario", summary = "Listar movimientos de inventario", description = "Obtiene todos los movimientos registrados en el inventario.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Inventario.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {

                List<EntityModel<Inventario>> inventarios = inventarioService.findAll()
                                .stream()
                                .map(inventario -> EntityModel.of(inventario,
                                                linkTo(methodOn(InventarioController.class)
                                                                .obtenerMovimientoPorId(inventario.getId()))
                                                                .withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                inventarios,
                                linkTo(methodOn(InventarioController.class)
                                                .listarMovimientosDeInventario())
                                                .withSelfRel());
        }

        @Operation(operationId = "obtenerMovimientoInventarioPorId", summary = "Buscar movimiento por ID", description = "Obtiene un movimiento de inventario según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Inventario.class))),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(

                        @Parameter(description = "ID del movimiento de inventario", example = "1") @PathVariable Long id) {

                Inventario inventario = inventarioService.findById(id);

                EntityModel<Inventario> recurso = EntityModel.of(inventario);

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .obtenerMovimientoPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .listarMovimientosDeInventario())
                                                .withRel("inventario"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "registrarMovimientoInventario", summary = "Registrar movimiento", description = "Registra un nuevo movimiento de inventario.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Inventario.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Inventario>> registrarMovimiento(

                        @Valid @RequestBody Inventario inventario) {

                Inventario nuevo = inventarioService.save(inventario);

                EntityModel<Inventario> recurso = EntityModel.of(nuevo);

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .obtenerMovimientoPorId(nuevo.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .listarMovimientosDeInventario())
                                                .withRel("inventario"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarMovimientoInventario", summary = "Actualizar movimiento", description = "Actualiza un movimiento de inventario existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Inventario.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Inventario>> actualizarMovimiento(

                        @Parameter(description = "ID del movimiento de inventario", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Inventario inventario) {

                inventarioService.findById(id);

                inventario.setId(id);

                Inventario actualizado = inventarioService.save(inventario);

                EntityModel<Inventario> recurso = EntityModel.of(actualizado);

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .obtenerMovimientoPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(InventarioController.class)
                                                .listarMovimientosDeInventario())
                                                .withRel("inventario"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarMovimientoInventario", summary = "Eliminar movimiento", description = "Elimina un movimiento de inventario.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Movimiento eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarMovimiento(

                        @Parameter(description = "ID del movimiento de inventario", example = "1") @PathVariable Long id) {

                inventarioService.findById(id);

                inventarioService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}