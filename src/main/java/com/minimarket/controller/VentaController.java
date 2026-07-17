package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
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

@Tag(name = "Ventas", description = "Endpoints para la gestión de ventas.")
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

        @Autowired
        private VentaService ventaService;

        @Operation(operationId = "listarVentas", summary = "Listar ventas", description = "Obtiene todas las ventas registradas.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Venta.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Venta>> listarVentas() {

                List<EntityModel<Venta>> ventas = ventaService.findAll()
                                .stream()
                                .map(venta -> EntityModel.of(venta,
                                                linkTo(methodOn(VentaController.class)
                                                                .obtenerVentaPorId(venta.getId()))
                                                                .withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                ventas,
                                linkTo(methodOn(VentaController.class)
                                                .listarVentas())
                                                .withSelfRel());
        }

        @Operation(operationId = "obtenerVentaPorId", summary = "Buscar venta por ID", description = "Obtiene una venta según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Venta encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Venta.class))),
                        @ApiResponse(responseCode = "404", description = "Venta no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(

                        @Parameter(description = "ID de la venta", example = "1") @PathVariable Long id) {

                Venta venta = ventaService.findById(id);

                EntityModel<Venta> recurso = EntityModel.of(venta);

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .obtenerVentaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .listarVentas())
                                                .withRel("ventas"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "crearVenta", summary = "Registrar venta", description = "Registra una nueva venta.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Venta registrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Venta.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Venta>> guardarVenta(

                        @Valid @RequestBody Venta venta) {

                Venta nueva = ventaService.save(venta);

                EntityModel<Venta> recurso = EntityModel.of(nueva);

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .obtenerVentaPorId(nueva.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .listarVentas())
                                                .withRel("ventas"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarVenta", summary = "Actualizar venta", description = "Actualiza una venta existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Venta actualizada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Venta.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Venta no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Venta>> actualizarVenta(

                        @Parameter(description = "ID de la venta", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Venta venta) {

                ventaService.findById(id);

                venta.setId(id);

                Venta actualizada = ventaService.save(venta);

                EntityModel<Venta> recurso = EntityModel.of(actualizada);

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .obtenerVentaPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(VentaController.class)
                                                .listarVentas())
                                                .withRel("ventas"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarVenta", summary = "Eliminar venta", description = "Elimina una venta registrada.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Venta eliminada correctamente"),
                        @ApiResponse(responseCode = "404", description = "Venta no encontrada"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarVenta(

                        @Parameter(description = "ID de la venta", example = "1") @PathVariable Long id) {

                ventaService.findById(id);

                ventaService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}