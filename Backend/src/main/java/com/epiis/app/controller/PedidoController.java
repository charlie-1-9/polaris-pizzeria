package com.epiis.app.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.epiis.app.business.PedidoBusiness;
import com.epiis.app.dto.DtoPedido;
import com.epiis.app.dto.DtoPedidoDetalle;

@RestController
@RequestMapping("/pedido")
@CrossOrigin(origins = "http://localhost:4200")
public class PedidoController {

    private final PedidoBusiness pedidoBusiness;

    public PedidoController(PedidoBusiness pedidoBusiness) {
        this.pedidoBusiness = pedidoBusiness;
    }

    @PostMapping(value = "/insert", consumes = "multipart/form-data")
    public ResponseEntity<?> insert(
            @RequestParam String nombreCliente,
            @RequestParam String tipoPedido,
            @RequestParam String metodoPago,
            @RequestParam(required = false) Integer mesa,
            @RequestParam String totalPagar) {

        DtoPedido dto = new DtoPedido();
        dto.setNombreCliente(nombreCliente);
        dto.setTipoPedido(tipoPedido);
        dto.setMetodoPago(metodoPago);
        dto.setMesa(mesa);
        dto.setTotalPagar(new BigDecimal(totalPagar));

        DtoPedido result = pedidoBusiness.insert(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idPedido", result.getIdPedido()));
    }

    @GetMapping("/getall")
    public List<DtoPedido> getAll() {
        return pedidoBusiness.getAll();
    }

    // 👀 CLIENTE
    @GetMapping("/estado/{idPedido}")
    public String getEstado(@PathVariable String idPedido) {
        return pedidoBusiness.getEstadoPorId(idPedido);
    }

    // 🔄 ADMIN — RSF-N03: transición de estados validada
    @PutMapping("/estado/{idPedido}")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable String idPedido,
            @RequestBody Map<String, String> body) {
        try {
            pedidoBusiness.cambiarEstado(idPedido, body.get("estado"));
            return ResponseEntity.ok(Map.of("message", "Estado actualizado correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // ❌ CANCELAR PEDIDO CON MOTIVO OBLIGATORIO (RSF-N04)
    @PutMapping("/cancelar/{idPedido}")
    public ResponseEntity<?> cancelar(
            @PathVariable String idPedido,
            @RequestBody Map<String, String> body) {
        try {
            pedidoBusiness.cancelarPedido(idPedido, body.get("motivo"));
            return ResponseEntity.ok(Map.of("message", "Pedido cancelado correctamente"));
        } catch (IllegalArgumentException e) {
            // motivo vacío u obligatorio no enviado
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            // el estado actual (ENTREGADO/CANCELADO) no permite cancelar
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/detalle/{idPedido}")
    public ResponseEntity<DtoPedidoDetalle> getDetallePedido(@PathVariable String idPedido) {
        DtoPedidoDetalle detalle = pedidoBusiness.getPedidoConDetalle(idPedido);
        return ResponseEntity.ok(detalle);
    }

}
