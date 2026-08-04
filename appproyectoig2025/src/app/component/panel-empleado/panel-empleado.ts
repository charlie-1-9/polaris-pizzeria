import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PedidoService } from '../../service/pedido-service';

@Component({
  selector: 'app-panel-empleado',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './panel-empleado.html',
  styleUrl: './panel-empleado.css',
})
export class PanelEmpleado implements OnInit {

  pedidos: any[] = [];
  cargando = false;
  pedidoSeleccionado: any = null;
  modalVisible = false;

  constructor(private pedidoService: PedidoService) {}

  ngOnInit(): void {
    this.cargarPedido();
  }

  cargarPedido() {
    this.cargando = true;

    this.pedidoService.getAll().subscribe({
      next: (res) => {
        this.pedidos = res;

        this.pedidos.forEach(p => {
          p.mostrarDetalle = false;
          
          this.pedidoService.getDetallePedido(p.idPedido).subscribe({
            next: (detalle) => {
              p.items = detalle.items;
              p.motivoCancelacion = detalle.motivoCancelacion;
            },
            error: () => {
              console.error('Error al cargar detalle del pedido', p.idPedido);
              p.items = []; 
            }
          });
        });

        this.cargando = false;
      },
      error: () => {
        alert('Error al cargar pedidos');
        this.cargando = false;
      }
    });
  }

  verDetalle(pedido: any) {
    this.pedidoSeleccionado = pedido;
    this.modalVisible = true;
    
    if (!pedido.items || pedido.items.length === 0) {
      this.cargarDetalle(pedido);
    }
  }

  cerrarModal() {
    this.modalVisible = false;
    setTimeout(() => {
      this.pedidoSeleccionado = null;
    }, 300);
  }

  cargarDetalle(pedido: any) {
    this.pedidoService.getDetallePedido(pedido.idPedido).subscribe({
      next: (detalle) => {
        pedido.items = detalle.items;
        pedido.motivoCancelacion = detalle.motivoCancelacion;
        
        if (this.pedidoSeleccionado && this.pedidoSeleccionado.idPedido === pedido.idPedido) {
          this.pedidoSeleccionado.items = detalle.items;
          this.pedidoSeleccionado.motivoCancelacion = detalle.motivoCancelacion;
        }
      },
      error: () => {
        console.error('Error al cargar detalle del pedido', pedido.idPedido);
        pedido.items = []; 
      }
    });
  }

  cambiarEstado(pedido: any, nuevoEstado: string) {
    this.pedidoService.cambioEstado(pedido.idPedido, nuevoEstado)
      .subscribe(() => {
        pedido.estado = nuevoEstado;
        
        if (this.pedidoSeleccionado && this.pedidoSeleccionado.idPedido === pedido.idPedido) {
          this.pedidoSeleccionado.estado = nuevoEstado;
        }
        
        if (nuevoEstado === 'LISTO' && this.modalVisible && this.pedidoSeleccionado.idPedido === pedido.idPedido) {
          setTimeout(() => {
            this.cerrarModal();
          }, 1500);
        }
      }, error => {
        console.error('Error al cambiar estado:', error);
        // RSF-N03: el backend rechaza saltos de estado no permitidos con un mensaje claro
        const mensaje = error?.error?.error || 'Error al cambiar el estado del pedido';
        alert(mensaje);
      });
  }

  // RSF-N04: cancelar un pedido solicitando siempre el motivo
  cancelarPedido(pedido: any) {
    const motivo = window.prompt('Ingrese el motivo de la cancelación (obligatorio):');

    if (motivo === null) {
      return; // el empleado canceló la acción
    }
    if (!motivo.trim()) {
      alert('El motivo de cancelación es obligatorio.');
      return;
    }

    this.pedidoService.cancelarPedido(pedido.idPedido, motivo.trim()).subscribe({
      next: () => {
        pedido.estado = 'CANCELADO';
        pedido.motivoCancelacion = motivo.trim();
        if (this.pedidoSeleccionado && this.pedidoSeleccionado.idPedido === pedido.idPedido) {
          this.pedidoSeleccionado.estado = 'CANCELADO';
          this.pedidoSeleccionado.motivoCancelacion = motivo.trim();
        }
      },
      error: (error) => {
        // 400: motivo faltante/ inválido — 409: el estado actual no permite cancelar
        const mensaje = error?.error?.error || 'No se pudo cancelar el pedido';
        alert(mensaje);
      }
    });
  }

  getEstadoIcon(estado: string): string {
    switch (estado?.toUpperCase()) {
      case 'ESPERA': return 'bi-clock';
      case 'PREPARACION': return 'bi-egg-fried';
      case 'LISTO': return 'bi-check-circle';
      case 'ENTREGADO': return 'bi-bag-check';
      case 'CANCELADO': return 'bi-x-circle';
      default: return 'bi-question-circle';
    }
  }
  
  getEstadoClass(estado: string): string {
    switch (estado?.toUpperCase()) {
      case 'ESPERA': return 'estado-espera';
      case 'PREPARACION': return 'estado-preparacion';
      case 'LISTO': return 'estado-listo';
      case 'ENTREGADO': return 'estado-entregado';
      case 'CANCELADO': return 'estado-cancelado';
      default: return 'estado-default';
    }
  }
}