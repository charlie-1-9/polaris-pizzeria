package com.epiis.app.business;

import java.sql.Timestamp;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.epiis.app.dataaccess.EmpleadoRepository;
import com.epiis.app.dataaccess.PedidoRepository;
import com.epiis.app.dataaccess.PedidoItemRepository;
import com.epiis.app.dto.DtoPedido;
import com.epiis.app.dto.DtoPedidoDetalle;
import com.epiis.app.dto.DtoPedidoItemDetalle;
import com.epiis.app.entity.Empleado;
import com.epiis.app.entity.Pedido;
import com.epiis.app.entity.PedidoItem;

@Service
public class PedidoBusiness {

    // RSF-N03: transiciones de estado permitidas (ESPERA -> PREPARACION -> LISTO -> ENTREGADO)
    private static final Map<Pedido.EstadoPedido, Pedido.EstadoPedido> TRANSICIONES_VALIDAS =
            new EnumMap<>(Pedido.EstadoPedido.class);
    static {
        TRANSICIONES_VALIDAS.put(Pedido.EstadoPedido.ESPERA, Pedido.EstadoPedido.PREPARACION);
        TRANSICIONES_VALIDAS.put(Pedido.EstadoPedido.PREPARACION, Pedido.EstadoPedido.LISTO);
        TRANSICIONES_VALIDAS.put(Pedido.EstadoPedido.LISTO, Pedido.EstadoPedido.ENTREGADO);
    }

    private final PedidoRepository pedidoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PedidoItemRepository pedidoItemRepository;

    public PedidoBusiness(PedidoRepository pedidoRepository,
                          EmpleadoRepository empleadoRepository,
                          PedidoItemRepository pedidoItemRepository) {
        this.pedidoRepository = pedidoRepository;
        this.empleadoRepository = empleadoRepository;
        this.pedidoItemRepository = pedidoItemRepository;
    }

    // 🔹 INSERTAR PEDIDO
    public DtoPedido insert(DtoPedido dto) {

        Timestamp now = new Timestamp(System.currentTimeMillis());

        Empleado empleado = empleadoRepository.findById(
                "11111111-1111-1111-1111-111111111111")
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        Pedido pedido = new Pedido();
        pedido.setIdPedido(UUID.randomUUID().toString());
        pedido.setEmpleado(empleado);
        pedido.setNombreCliente(dto.getNombreCliente());
        pedido.setTipoPedido(Pedido.TipoPedido.valueOf(dto.getTipoPedido().toUpperCase()));
        pedido.setMetodoPago(Pedido.MetodoPago.valueOf(dto.getMetodoPago().toUpperCase()));

        if (pedido.getTipoPedido() == Pedido.TipoPedido.MESA) {
            pedido.setMesa(dto.getMesa());
        }

        pedido.setEstado(Pedido.EstadoPedido.ESPERA);
        pedido.setTotalPagar(dto.getTotalPagar().doubleValue());
        pedido.setCreatedAt(now);
        pedido.setUpdatedAt(now);

        pedidoRepository.save(pedido);

        dto.setIdPedido(pedido.getIdPedido());
        dto.setEstado(pedido.getEstado().name());

        return dto;
    }

    // 🔹 LISTAR TODOS LOS PEDIDOS
    public List<DtoPedido> getAll() {
        List<DtoPedido> lista = new ArrayList<>();

        for (Pedido p : pedidoRepository.findAll()) {
            DtoPedido dto = new DtoPedido();
            dto.setIdPedido(p.getIdPedido());
            dto.setNombreCliente(p.getNombreCliente());
            dto.setTipoPedido(p.getTipoPedido().name());
            dto.setMetodoPago(p.getMetodoPago().name());
            dto.setEstado(p.getEstado().name());
            dto.setMesa(p.getMesa());
            dto.setTotalPagar(java.math.BigDecimal.valueOf(p.getTotalPagar()));
            dto.setMotivoCancelacion(p.getMotivoCancelacion());
            lista.add(dto);
        }
        return lista;
    }

    // 🔹 OBTENER ESTADO POR ID (CLIENTE)
    public String getEstadoPorId(String idPedido) {
        return pedidoRepository.obtenerEstadoPorId(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"))
                .name();
    }

    // 🔹 CAMBIAR ESTADO (ADMIN) — RSF-N03: valida que la transición sea la permitida
    public void cambiarEstado(String idPedido, String nuevoEstadoStr) {

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        Pedido.EstadoPedido estadoActual = pedido.getEstado();
        Pedido.EstadoPedido nuevoEstado;
        try {
            nuevoEstado = Pedido.EstadoPedido.valueOf(nuevoEstadoStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Estado '" + nuevoEstadoStr + "' no es válido");
        }

        if (estadoActual == Pedido.EstadoPedido.CANCELADO
                || estadoActual == Pedido.EstadoPedido.ENTREGADO) {
            throw new IllegalStateException(
                    "No se puede modificar un pedido en estado " + estadoActual);
        }

        Pedido.EstadoPedido siguientePermitido = TRANSICIONES_VALIDAS.get(estadoActual);
        if (siguientePermitido == null || siguientePermitido != nuevoEstado) {
            throw new IllegalStateException(
                    "Transición no permitida: " + estadoActual + " -> " + nuevoEstado);
        }

        pedido.setEstado(nuevoEstado);
        pedido.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        pedidoRepository.save(pedido);
    }

    // 🔹 CANCELAR PEDIDO CON MOTIVO OBLIGATORIO (RSF-N04)
    public void cancelarPedido(String idPedido, String motivo) {

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("El motivo de cancelación es obligatorio");
        }

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        if (pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO
                || pedido.getEstado() == Pedido.EstadoPedido.CANCELADO) {
            throw new IllegalStateException(
                    "El estado actual (" + pedido.getEstado() + ") no permite la cancelación");
        }

        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        pedido.setMotivoCancelacion(motivo.trim());
        pedido.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        pedidoRepository.save(pedido);
    }

    // 🔹 OBTENER PEDIDO CON DETALLE DE ITEMS
    public DtoPedidoDetalle getPedidoConDetalle(String idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        DtoPedidoDetalle detalle = new DtoPedidoDetalle();
        detalle.setIdPedido(pedido.getIdPedido());
        detalle.setNombreCliente(pedido.getNombreCliente());
        detalle.setEstado(pedido.getEstado().name());
        detalle.setTipoPedido(pedido.getTipoPedido().name());
        detalle.setMetodoPago(pedido.getMetodoPago().name());
        detalle.setMesa(pedido.getMesa());
        detalle.setTotalPagar(java.math.BigDecimal.valueOf(pedido.getTotalPagar()));
        detalle.setMotivoCancelacion(pedido.getMotivoCancelacion());

        // 🔹 Listar items del pedido usando el método corregido
        List<PedidoItem> items = pedidoItemRepository.findByPedido_IdPedido(idPedido);
        List<DtoPedidoItemDetalle> itemsDto = new ArrayList<>();
        for (PedidoItem pi : items) {
            DtoPedidoItemDetalle itemDto = new DtoPedidoItemDetalle();
            itemDto.setIdItem(pi.getIdItem());
            itemDto.setNombreProducto(pi.getProducto().getNombre());
            itemDto.setCantidad(pi.getCantidad());
            itemDto.setPrecioUnitarioFinal(pi.getPrecioUnitarioFinal());
            itemsDto.add(itemDto);
        }
        detalle.setItems(itemsDto);

        return detalle;
    }
}
