package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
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

@Tag(name = "Detalle de Ventas", description = "Endpoints para la gestión de los detalles de venta.")
@RestController
@RequestMapping("/api/detalle-ventas")
public class DetalleVentaController {

        @Autowired
        private DetalleVentaService detalleVentaService;

        @Operation(operationId = "listarDetalleVentas", summary = "Listar detalles de venta", description = "Obtiene todos los detalles de venta registrados.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DetalleVenta.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<DetalleVenta>> listarDetalleVentas() {

                List<EntityModel<DetalleVenta>> detalles = detalleVentaService.findAll()
                                .stream()
                                .map(detalle -> EntityModel.of(detalle,
                                                linkTo(methodOn(DetalleVentaController.class)
                                                                .obtenerDetalleVentaPorId(detalle.getId()))
                                                                .withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                detalles,
                                linkTo(methodOn(DetalleVentaController.class)
                                                .listarDetalleVentas())
                                                .withSelfRel());
        }

        @Operation(operationId = "obtenerDetalleVentaPorId", summary = "Buscar detalle por ID", description = "Obtiene un detalle de venta según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Detalle encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DetalleVenta.class))),
                        @ApiResponse(responseCode = "404", description = "Detalle no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<DetalleVenta>> obtenerDetalleVentaPorId(

                        @Parameter(description = "ID del detalle de venta", example = "1") @PathVariable Long id) {

                DetalleVenta detalleVenta = detalleVentaService.findById(id);

                EntityModel<DetalleVenta> recurso = EntityModel.of(detalleVenta);

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .obtenerDetalleVentaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .listarDetalleVentas())
                                                .withRel("detalleVentas"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "crearDetalleVenta", summary = "Registrar detalle de venta", description = "Registra un nuevo detalle de venta.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Detalle registrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DetalleVenta.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<DetalleVenta>> guardarDetalleVenta(

                        @Valid @RequestBody DetalleVenta detalleVenta) {

                DetalleVenta nuevo = detalleVentaService.save(detalleVenta);

                EntityModel<DetalleVenta> recurso = EntityModel.of(nuevo);

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .obtenerDetalleVentaPorId(nuevo.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .listarDetalleVentas())
                                                .withRel("detalleVentas"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarDetalleVenta", summary = "Actualizar detalle de venta", description = "Actualiza un detalle de venta existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Detalle actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DetalleVenta.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Detalle no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<DetalleVenta>> actualizarDetalleVenta(

                        @Parameter(description = "ID del detalle de venta", example = "1") @PathVariable Long id,

                        @Valid @RequestBody DetalleVenta detalleVenta) {

                detalleVentaService.findById(id);

                detalleVenta.setId(id);

                DetalleVenta actualizado = detalleVentaService.save(detalleVenta);

                EntityModel<DetalleVenta> recurso = EntityModel.of(actualizado);

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .obtenerDetalleVentaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(DetalleVentaController.class)
                                                .listarDetalleVentas())
                                                .withRel("detalleVentas"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarDetalleVenta", summary = "Eliminar detalle de venta", description = "Elimina un detalle de venta registrado.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Detalle eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Detalle no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarDetalleVenta(

                        @Parameter(description = "ID del detalle de venta", example = "1") @PathVariable Long id) {

                detalleVentaService.findById(id);

                detalleVentaService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}