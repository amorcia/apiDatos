package com.proyecto.apidatos.entidades;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "\"attachment\"")
public class AdjuntoEntidad {

    @Id
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarea_id")
    private TareaEntidad tarea;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comentario_id")
    private ComentarioEntidad comentario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subido_por_id", nullable = false)
    private UsuarioEntidad subidoPor;

    @Column(name = "fecha_subida")
    private LocalDateTime fechaSubida;

    // getters y setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public TareaEntidad getTarea() {
        return tarea;
    }

    public void setTarea(TareaEntidad tarea) {
        this.tarea = tarea;
    }

    public ComentarioEntidad getComentario() {
        return comentario;
    }

    public void setComentario(ComentarioEntidad comentario) {
        this.comentario = comentario;
    }

    public UsuarioEntidad getSubidoPor() {
        return subidoPor;
    }

    public void setSubidoPor(UsuarioEntidad subidoPor) {
        this.subidoPor = subidoPor;
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }
}
