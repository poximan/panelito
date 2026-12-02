package servicoop.comunic.panelito.core.model

import org.json.JSONArray
import org.json.JSONObject

object ProxmoxStateParser {
    fun parse(raw: String): ProxmoxState {
        val source = JSONObject(raw)
        val missingSource = source.optJSONArray("missing") ?: JSONArray()
        val missing = buildList {
            for (index in 0 until missingSource.length()) add(missingSource.optInt(index))
        }
        val vmSource = source.optJSONArray("vms") ?: JSONArray()
        val vms = buildList {
            for (index in 0 until vmSource.length()) {
                val vm = vmSource.optJSONObject(index) ?: continue
                val vmid = vm.optInt("vmid")
                val status = vm.optString("status", "desconocido")
                add(
                    ProxmoxVm(
                        vmid = vmid,
                        name = vm.optString("name", "VM $vmid"),
                        status = status,
                        statusDisplay = vm.optString("status_display", status.uppercase()),
                        cpus = vm.optInt("cpus"),
                        cpuPct = optionalDouble(vm, "cpu_pct"),
                        memUsedGb = optionalDouble(vm, "mem_used_gb"),
                        memTotalGb = optionalDouble(vm, "mem_total_gb"),
                        memPct = optionalDouble(vm, "mem_pct"),
                        diskUsedGb = vm.optDouble("disk_used_gb", 0.0),
                        diskTotalGb = optionalDouble(vm, "disk_total_gb"),
                        diskPct = optionalDouble(vm, "disk_pct"),
                        diskReadBytes = optionalDouble(vm, "disk_read_bytes"),
                        diskWriteBytes = optionalDouble(vm, "disk_write_bytes"),
                        diskReadRateBps = vm.optDouble("disk_read_rate_bps", 0.0),
                        diskWriteRateBps = vm.optDouble("disk_write_rate_bps", 0.0),
                        uptime = (vm.opt("uptime_human") as? String)?.takeIf { it.isNotBlank() },
                    )
                )
            }
        }
        return ProxmoxState(
            status = source.optString("status", "offline"),
            timestamp = source.optString("ts", ""),
            node = source.optString("node", ""),
            error = source.optString("error", "").takeIf { it.isNotBlank() },
            missing = missing,
            vms = vms,
        )
    }

    private fun optionalDouble(source: JSONObject, key: String): Double? =
        source.optDouble(key, Double.NaN).takeUnless { it.isNaN() }
}
