package ai.venice.blespam

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DeviceAdapter(private val onClick: (Device) -> Unit) :
    RecyclerView.Adapter<DeviceAdapter.VH>() {

    private val items = ArrayList<Device>()
    private var selectedMac: String? = null

    fun upsert(d: Device) {
        val i = items.indexOfFirst { it.mac == d.mac }
        if (i >= 0) { items[i] = d; notifyItemChanged(i) } else { items.add(d); notifyItemInserted(items.size - 1) }
    }

    fun clear() { items.clear(); selectedMac = null; notifyDataSetChanged() }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_device, p, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val d = items[pos]
        h.name.text = d.label
        h.mac.text = d.mac
        h.rssi.text = "${d.rssi} dBm"
        h.itemView.isActivated = d.mac == selectedMac
        h.itemView.setOnClickListener {
            selectedMac = d.mac
            notifyDataSetChanged()
            onClick(d)
        }
    }

    class VH(v: android.view.View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.name)
        val mac: TextView = v.findViewById(R.id.mac)
        val rssi: TextView = v.findViewById(R.id.rssi)
    }
}
