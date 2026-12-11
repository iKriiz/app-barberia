package com.example.appbarberia

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdaptadorCitas(
    private var citas: List<Cita>,
    private val esVistaOcultas: Boolean,
    private val onEditarClick: (Cita) -> Unit,
    private val onOcultarRestaurarClick: (Cita) -> Unit,
    private val onEliminarClick: (Cita) -> Unit,
    private val onTarjetaClick: (Cita) -> Unit
) : RecyclerView.Adapter<AdaptadorCitas.CitaViewHolder>() {

    class CitaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivFotoCita: ImageView = itemView.findViewById(R.id.ivFotoCita)
        val tvClienteCita: TextView = itemView.findViewById(R.id.tvClienteCita)
        val tvServicioBarbero: TextView = itemView.findViewById(R.id.tvServicioBarbero)
        val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
        val tvTelefonoCita: TextView = itemView.findViewById(R.id.tvTelefonoCita)
        val btnEditarCita: Button = itemView.findViewById(R.id.btnEditarCita)
        val btnOcultarRestaurar: Button = itemView.findViewById(R.id.btnOcultarRestaurar)
        val btnEliminarCita: Button = itemView.findViewById(R.id.btnEliminarCita)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cita, parent, false)
        return CitaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = citas[position]
        val contexto = holder.itemView.context

        holder.tvClienteCita.text = cita.cliente
        holder.tvServicioBarbero.text = "${cita.servicio} • ${cita.barbero}"
        holder.tvFechaHora.text = "${cita.fecha}  —  ${cita.hora}"

        if (cita.telefono.isNotBlank()) {
            holder.tvTelefonoCita.visibility = View.VISIBLE
            holder.tvTelefonoCita.text = "Tel: ${cita.telefono}"
        } else {
            holder.tvTelefonoCita.visibility = View.GONE
        }

        if (!cita.fotoUri.isNullOrBlank()) {
            try {
                holder.ivFotoCita.setImageURI(Uri.parse(cita.fotoUri))
            } catch (_: Exception) {
                holder.ivFotoCita.setImageResource(android.R.drawable.ic_menu_camera)
            }
        } else {
            holder.ivFotoCita.setImageResource(android.R.drawable.ic_menu_camera)
        }

        // Pantalla oculta
        holder.btnEditarCita.visibility = if (esVistaOcultas) View.GONE else View.VISIBLE
        holder.btnOcultarRestaurar.text = if (esVistaOcultas) {
            contexto.getString(R.string.accion_restaurar)
        } else {
            contexto.getString(R.string.accion_ocultar)
        }

        holder.btnEditarCita.setOnClickListener { onEditarClick(cita) }
        holder.btnOcultarRestaurar.setOnClickListener { onOcultarRestaurarClick(cita) }
        holder.btnEliminarCita.setOnClickListener { onEliminarClick(cita) }
        holder.itemView.setOnClickListener { onTarjetaClick(cita) }
    }

    override fun getItemCount(): Int = citas.size

    fun actualizarLista(nuevaLista: List<Cita>) {
        citas = nuevaLista
        notifyDataSetChanged()
    }
}