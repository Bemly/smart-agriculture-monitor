<template>
  <div class="digital-twin">
    <PageHeader title="数字孪生" subtitle="三维温室实时监控" icon="el-icon-cpu">
      <template #actions>
        <el-button :type="autoRefresh ? 'primary' : 'default'" icon="el-icon-refresh" @click="toggleAutoRefresh">
          {{ autoRefresh ? '自动刷新已开启' : '开启自动刷新' }}
        </el-button>
        <el-button icon="el-icon-refresh-right" :loading="refreshing" @click="refreshAll">立即刷新</el-button>
      </template>
    </PageHeader>

    <section class="device-bar">
      <div class="device-select">
        <span class="device-label">当前设备</span>
        <el-select v-model="selectedKey" placeholder="请选择感知设备" :disabled="!devices.length" filterable>
          <el-option
            v-for="device in devices"
            :key="device.deviceKey"
            :value="device.deviceKey"
            :label="deviceLabel(device)"
          >
            <span>{{ deviceLabel(device) }}</span>
            <span class="device-option-status">{{ device.active === 2 ? '已激活' : '未激活' }}</span>
          </el-option>
        </el-select>
      </div>
      <div class="device-summary">
        <span><i class="summary-dot green"></i>{{ devices.length }} 个设备</span>
        <span><i class="summary-dot amber"></i>当前数据：{{ hasTelemetry ? '已读取' : '暂无' }}</span>
        <span class="update-time">最近读取：{{ lastReadText }}</span>
      </div>
    </section>

    <section class="twin-grid">
      <article class="scene-card" v-loading="loading && !devices.length">
        <div class="card-heading">
          <div>
            <span class="panel-eyebrow">GREENHOUSE DIGITAL TWIN</span>
            <h2>温室三维视图</h2>
          </div>
          <span class="scene-badge"><i class="status-dot"></i>3D 实时场景</span>
        </div>
        <GreenhouseScene
          :devices="devices"
          :selected-key="selectedKey"
          :roof-open="roofOpen"
          :control-pending="controlPending"
          @select="selectedKey = $event"
          @toggle-roof="handleRoofChange"
        />
        <div class="scene-help"><i class="el-icon-mouse"></i>拖拽旋转 · 滚轮缩放 · 点击传感器查看数据</div>
      </article>

      <aside class="telemetry-panel">
        <div class="telemetry-heading">
          <div>
            <span class="panel-eyebrow">LIVE TELEMETRY</span>
            <h2>{{ selectedDevice ? selectedDevice.name : '设备遥测' }}</h2>
          </div>
          <el-tag :type="selectedDevice && selectedDevice.active === 2 ? 'success' : 'info'">
            {{ selectedDevice && selectedDevice.active === 2 ? '已激活' : '未激活' }}
          </el-tag>
        </div>

        <div v-if="!selectedDevice" class="telemetry-empty">
          <i class="el-icon-cpu"></i>
          <strong>暂无可用设备</strong>
          <span>设备接入后会自动显示在三维场景中</span>
        </div>
        <template v-else>
          <div class="device-id">{{ selectedDevice.deviceKey }}</div>
          <div class="device-control">
            <div class="control-copy">
              <span>顶棚控制</span>
              <strong>{{ roofStateText }}</strong>
            </div>
            <el-switch
              :value="roofOpen"
              :disabled="controlPending || !canControl"
              active-color="#16634d"
              inactive-color="#a7b5ae"
              @change="handleRoofChange"
            />
            <p :class="{ pending: controlPending }"><i class="el-icon-info"></i>{{ controlFeedback }}</p>
          </div>
          <div v-if="!hasTelemetry" class="telemetry-empty compact">
            <i class="el-icon-data-line"></i>
            <strong>暂无遥测数据</strong>
            <span>请检查设备连接或等待下一条上报</span>
          </div>
          <div v-else class="metric-list">
            <div
              v-for="metric in metrics"
              :key="metric.key"
              class="metric-card"
              :style="{ '--metric-color': metric.color }"
            >
              <div class="metric-top">
                <span>{{ metric.label }}</span><i :class="metric.icon"></i>
              </div>
              <div class="metric-value">
                {{ formatValue(metric) }}<small>{{ metric.unit }}</small>
              </div>
              <div class="metric-track"><span :style="{ width: metricPercent(metric) + '%' }"></span></div>
            </div>
          </div>
          <div v-if="extraMetrics.length" class="extra-metrics">
            <h3>其他指标</h3>
            <div v-for="item in extraMetrics" :key="item.key">
              <span>{{ item.key }}</span><strong>{{ item.value }}</strong>
            </div>
          </div>
        </template>
      </aside>
    </section>
  </div>
</template>

<script>
import { twinApi } from '@/api';
import GreenhouseScene from '@/components/GreenhouseScene.vue';
import PageHeader from '@/components/PageHeader.vue';

const METRICS = [
  {
    key: 'air_temperature',
    label: '空气温度',
    unit: '°C',
    icon: 'el-icon-odometer',
    color: '#d97757',
    min: -20,
    max: 60
  },
  { key: 'air_humidity', label: '空气湿度', unit: '%', icon: 'el-icon-umbrella', color: '#4c9ab5', min: 0, max: 100 },
  {
    key: 'soil_temperature',
    label: '土壤温度',
    unit: '°C',
    icon: 'el-icon-odometer',
    color: '#b07a4f',
    min: -20,
    max: 60
  },
  { key: 'soil_humidity', label: '土壤湿度', unit: '%', icon: 'el-icon-umbrella', color: '#6b9b58', min: 0, max: 100 },
  { key: 'illumination', label: '光照强度', unit: 'lux', icon: 'el-icon-sunny', color: '#c59a35', min: 0, max: 100000 },
  { key: 'co2', label: '二氧化碳', unit: 'ppm', icon: 'el-icon-bottom-left', color: '#7185a6', min: 300, max: 2000 }
];

export default {
  name: 'DigitalTwin',
  components: { GreenhouseScene, PageHeader },
  data() {
    return {
      devices: [],
      selectedKey: '',
      snapshot: null,
      loading: false,
      refreshing: false,
      autoRefresh: false,
      controlPending: false,
      pendingRoofValue: null,
      pollTimer: null
    };
  },
  computed: {
    selectedDevice() {
      return this.devices.find((device) => device.deviceKey === this.selectedKey) || null;
    },
    telemetry() {
      return this.snapshot?.data || {};
    },
    hasTelemetry() {
      return Object.keys(this.telemetry).length > 0;
    },
    hasRoofState() {
      return ['on_off', 'roof_open', 'roof_state'].some((key) => this.telemetry[key] !== undefined);
    },
    roofOpen() {
      const value = this.telemetry.on_off ?? this.telemetry.roof_open ?? this.telemetry.roof_state;
      return ['1', 'true', 'on', 'open', '开启'].includes(String(value).toLowerCase());
    },
    roofStateText() {
      if (!this.hasRoofState) return '状态未知';
      return this.roofOpen ? '顶棚已开启' : '顶棚已关闭';
    },
    canControl() {
      return this.$store.getters['permission/hasPermission']('twin:control');
    },
    controlFeedback() {
      if (this.controlPending) return '指令已发送，等待设备回传';
      if (!this.hasRoofState) return '等待设备回传状态';
      return '实时状态已同步';
    },
    metrics() {
      return METRICS.map((metric) => ({ ...metric, value: this.telemetry[metric.key] }));
    },
    extraMetrics() {
      const known = new Set(METRICS.map((metric) => metric.key));
      return Object.entries(this.telemetry)
        .filter(([key]) => !known.has(key))
        .map(([key, value]) => ({ key, value: typeof value === 'object' ? JSON.stringify(value) : String(value) }));
    },
    lastReadText() {
      return this.snapshot?.readAt
        ? new Date(this.snapshot.readAt).toLocaleTimeString('zh-CN', { hour12: false })
        : '--';
    }
  },
  watch: {
    selectedKey: {
      handler(value) {
        this.controlPending = false;
        this.pendingRoofValue = null;
        if (value) this.refreshSnapshot();
      }
    }
  },
  created() {
    this.refreshAll();
    if (this.autoRefresh) this.startPolling();
  },
  beforeDestroy() {
    this.stopPolling();
  },
  methods: {
    deviceLabel(device) {
      return `${device.name || '未命名设备'} · ${device.deviceKey}`;
    },
    formatValue(metric) {
      if (metric.value === undefined || metric.value === null || metric.value === '') return '--';
      const value = Number(metric.value);
      if (Number.isNaN(value)) return String(metric.value);
      return value.toFixed(metric.key === 'co2' || metric.key === 'illumination' ? 0 : 1);
    },
    metricPercent(metric) {
      const value = Number(metric.value);
      if (!Number.isFinite(value)) return 0;
      return Math.max(0, Math.min(100, ((value - metric.min) / (metric.max - metric.min)) * 100));
    },
    async refreshAll() {
      this.loading = true;
      try {
        const { deviceList = [] } = await twinApi.listTwinDevices();
        this.devices = deviceList;
        const selectionChanged = !this.devices.some((device) => device.deviceKey === this.selectedKey);
        if (selectionChanged) {
          this.selectedKey = this.devices.length ? this.devices[0].deviceKey : '';
          this.snapshot = null;
        } else if (this.selectedKey) {
          await this.refreshSnapshot();
        }
      } catch (error) {
        this.$message.error(error.message || '获取数字孪生设备失败');
      } finally {
        this.loading = false;
      }
    },
    async refreshSnapshot() {
      if (!this.selectedKey) return;
      this.refreshing = true;
      try {
        const { snapshot } = await twinApi.getTwinSnapshot(this.selectedKey);
        this.snapshot = snapshot;
        if (this.controlPending && this.hasRoofState && this.roofOpen === this.pendingRoofValue) {
          this.controlPending = false;
          this.pendingRoofValue = null;
          this.$message.success('设备状态已回传');
        }
      } catch (error) {
        this.$message.error(error.message || '获取设备遥测失败');
      } finally {
        this.refreshing = false;
      }
    },
    async handleRoofChange(value) {
      if (!this.selectedKey || this.controlPending) return;
      if (!this.canControl) {
        this.$message.warning('当前账号没有设备控制权限');
        return;
      }
      this.controlPending = true;
      this.pendingRoofValue = value;
      try {
        await twinApi.sendTwinCommand(this.selectedKey, value ? 1 : 0);
        this.$message.success('控制指令已发送，等待设备回传');
        await this.refreshSnapshot();
      } catch (error) {
        this.controlPending = false;
        this.pendingRoofValue = null;
        this.$message.error(error.message || '设备控制失败');
      }
    },
    toggleAutoRefresh() {
      this.autoRefresh = !this.autoRefresh;
      if (this.autoRefresh) {
        this.startPolling();
        this.refreshSnapshot();
      } else {
        this.stopPolling();
      }
    },
    startPolling() {
      this.stopPolling();
      this.pollTimer = window.setInterval(() => {
        if (document.visibilityState === 'visible') this.refreshSnapshot();
      }, 10000);
    },
    stopPolling() {
      if (this.pollTimer) window.clearInterval(this.pollTimer);
      this.pollTimer = null;
    }
  }
};
</script>

<style scoped>
.digital-twin {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.device-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 20px;
  border: 1px solid var(--color-border);
  border-radius: 14px;
  background: #fff;
  box-shadow: var(--shadow-card);
}

.device-select {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 12px;
}

.device-label {
  flex: 0 0 auto;
  color: #7d9086;
  font-size: 12px;
}

.device-select >>> .el-input__inner {
  width: 320px;
}

.device-option-status {
  float: right;
  color: #94a49c;
  font-size: 11px;
}

.device-summary {
  display: flex;
  align-items: center;
  gap: 18px;
  color: #7f9188;
  font-size: 11px;
}

.device-summary > span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.summary-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.summary-dot.green {
  background: #6c9d52;
}

.summary-dot.amber {
  background: #c59a35;
}

.update-time {
  color: #a0ada6;
}

.twin-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 20px;
}

.scene-card,
.telemetry-panel {
  min-width: 0;
  border: 1px solid var(--color-border);
  border-radius: 16px;
  background: #fff;
  box-shadow: var(--shadow-card);
}

.scene-card {
  padding: 20px;
}

.card-heading,
.telemetry-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.panel-eyebrow {
  display: block;
  margin-bottom: 5px;
  color: #99a89f;
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.16em;
}

.card-heading h2,
.telemetry-heading h2 {
  color: #244439;
  font-size: 17px;
  font-weight: 650;
}

.scene-badge {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 7px 10px;
  border-radius: 16px;
  color: #688275;
  background: #f1f6f2;
  font-size: 10px;
}

.scene-help {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding-top: 14px;
  color: #93a299;
  font-size: 10px;
}

.telemetry-panel {
  padding: 22px;
}

.device-id {
  margin: -6px 0 16px;
  overflow: hidden;
  color: #9aa8a0;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.device-control {
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: center;
  gap: 8px 12px;
  margin-bottom: 16px;
  padding: 14px;
  border: 1px solid #dce9e1;
  border-radius: 11px;
  background: #f2f8f4;
}

.control-copy {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.control-copy span {
  color: #81948a;
  font-size: 10px;
}

.control-copy strong {
  color: #315846;
  font-size: 13px;
  font-weight: 600;
}

.device-control p {
  display: flex;
  grid-column: 1 / -1;
  align-items: center;
  gap: 5px;
  color: #8b9d93;
  font-size: 9px;
}

.device-control p.pending {
  color: #ad8235;
}

.metric-list {
  display: grid;
  gap: 10px;
}

.metric-card {
  padding: 13px 14px;
  border: 1px solid #e9efeb;
  border-radius: 11px;
  background: #fbfcfb;
}

.metric-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #809187;
  font-size: 11px;
}

.metric-top i {
  color: var(--metric-color);
  font-size: 15px;
}

.metric-value {
  margin: 7px 0 9px;
  color: #284b3d;
  font-size: 24px;
  font-weight: 650;
  line-height: 1;
}

.metric-value small {
  margin-left: 5px;
  color: #96a59d;
  font-size: 10px;
  font-weight: 400;
}

.metric-track {
  height: 3px;
  overflow: hidden;
  border-radius: 3px;
  background: #e9efeb;
}

.metric-track span {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: var(--metric-color);
  transition: width 0.4s ease;
}

.telemetry-empty {
  display: flex;
  min-height: 360px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 10px;
  color: #91a198;
  text-align: center;
}

.telemetry-empty i {
  margin-bottom: 6px;
  color: #aec2b6;
  font-size: 40px;
}

.telemetry-empty strong {
  color: #607a6d;
  font-size: 14px;
  font-weight: 550;
}

.telemetry-empty span {
  font-size: 11px;
}

.telemetry-empty.compact {
  min-height: 260px;
}

.extra-metrics {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid #edf1ef;
}

.extra-metrics h3 {
  margin-bottom: 10px;
  color: #70867a;
  font-size: 11px;
  font-weight: 600;
}

.extra-metrics > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 6px 0;
  color: #8b9c93;
  font-size: 10px;
}

.extra-metrics strong {
  overflow: hidden;
  color: #4c675a;
  font-weight: 500;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 1180px) {
  .twin-grid {
    grid-template-columns: 1fr;
  }

  .metric-list {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .device-bar {
    align-items: flex-start;
    flex-direction: column;
  }

  .device-select {
    width: 100%;
    align-items: flex-start;
    flex-direction: column;
  }

  .device-select >>> .el-input__inner {
    width: 100%;
  }

  .device-summary {
    width: 100%;
    flex-wrap: wrap;
    gap: 10px 14px;
  }

  .metric-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .scene-card,
  .telemetry-panel {
    padding: 16px;
  }
}
</style>
