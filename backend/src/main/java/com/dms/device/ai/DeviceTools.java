package com.dms.device.ai;

import com.dms.device.entity.Device;
import com.dms.device.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 设备管理 AI 工具集（Spring AI Tool Calling）
 *
 * <p>DeepSeek 在回答用户问题时会自动调用这些方法读取真实设备数据，
 * 避免大模型编造不存在的设备信息。</p>
 */
@Component
@RequiredArgsConstructor
public class DeviceTools {

    private final DeviceService deviceService;

    @Tool(description = "查询设备总体统计：设备总数、在用/闲置/维修中/已报废数量，以及机房、教室、宿舍的设备数量")
    public String deviceOverview() {
        return deviceService.aiSummary();
    }

    @Tool(description = "按关键字查询设备明细。keyword 可匹配设备名称、编号、品牌、型号或场所名称；status 可传 在用/闲置/维修中/已报废；className 可传班级名称关键字，三者都可为空")
    public String searchDevices(String keyword, String status, String className) {
        List<Device> devices = deviceService.aiQuery(keyword, status, className, 15);
        if (devices.isEmpty()) {
            return "没有查询到符合条件的设备。";
        }
        deviceService.enrich(devices);
        StringBuilder sb = new StringBuilder("共查询到 " + devices.size() + " 台设备：");
        for (Device d : devices) {
            sb.append("\n- ").append(d.getDeviceName())
                    .append("（编号 ").append(d.getDeviceCode()).append("）")
                    .append("，分类：").append(d.getCategoryName())
                    .append("，归属：").append(d.getDeptName())
                    .append("，位置：").append(DeviceService.LOCATION_NAMES.getOrDefault(d.getLocationType(), "未知"))
                    .append(" ").append(d.getRoomName() == null ? "" : d.getRoomName())
                    .append("，状态：").append(DeviceService.STATUS_NAMES.getOrDefault(d.getStatus(), "未知"));
        }
        return sb.toString();
    }

    @Tool(description = "按班级名称查询该班级的设备使用情况，className 传班级名称关键字，例如 24级计算机科学与技术1班")
    public String classDeviceOverview(String className) {
        return deviceService.aiClassSummary(className);
    }

    @Tool(description = "查询最近的设备维修工单情况，包括待处理、维修中、已完成的工单数量和故障明细")
    public String repairOverview() {
        return deviceService.aiRepairSummary();
    }
}
