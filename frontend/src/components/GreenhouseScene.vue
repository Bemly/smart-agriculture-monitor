<template>
  <div ref="host" class="scene-host">
    <img v-if="!supported" class="scene-fallback" src="@/assets/images/greenhouse-hero.webp" alt="智能温室监控场景" />
    <template v-else>
      <div class="scene-status"><span class="status-dot"></span>{{ devices.length }} 个感知节点</div>
      <div v-if="selectedDevice" class="scene-popup">
        <div class="popup-copy">
          <strong>{{ selectedDevice.name }}</strong><span>{{ selectedDevice.deviceKey }}</span>
        </div>
        <button type="button" :disabled="controlPending" @click="$emit('toggle-roof', !roofOpen)">
          <i :class="roofOpen ? 'el-icon-close' : 'el-icon-open'"></i>
          {{ controlPending ? '等待回传' : roofOpen ? '关闭顶棚' : '开启顶棚' }}
        </button>
      </div>
      <div class="scene-controls">
        <button type="button" title="重置视角" @click="resetView"><i class="el-icon-aim"></i></button>
        <button type="button" :class="{ active: autoRotate }" title="自动环绕" @click="autoRotate = !autoRotate">
          <i class="el-icon-refresh"></i>
        </button>
      </div>
      <div class="scene-legend">
        <span><i class="legend-dot normal"></i>传感器</span><span><i class="legend-dot selected"></i>当前设备</span>
      </div>
    </template>
  </div>
</template>

<script>
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';

export default {
  name: 'GreenhouseScene',
  props: {
    devices: { type: Array, default: () => [] },
    selectedKey: { type: String, default: '' },
    roofOpen: { type: Boolean, default: false },
    controlPending: { type: Boolean, default: false }
  },
  data() {
    return { supported: true, autoRotate: false, roofProgress: 0 };
  },
  computed: {
    selectedDevice() {
      return this.devices.find((device) => device.deviceKey === this.selectedKey) || null;
    }
  },
  watch: {
    devices: {
      handler() {
        this.updateMarkers();
      }
    },
    selectedKey() {
      this.updateSelection();
    },
    autoRotate(value) {
      if (this.controls) this.controls.autoRotate = value;
    }
  },
  mounted() {
    try {
      this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false, powerPreference: 'high-performance' });
    } catch (error) {
      this.supported = false;
      return;
    }
    this.initScene();
  },
  beforeDestroy() {
    this.resizeObserver?.disconnect();
    cancelAnimationFrame(this.animationFrame);
    this.controls?.dispose();
    this.disposeObject(this.scene);
    this.renderer?.dispose();
    this.renderer?.forceContextLoss();
    this.renderer?.domElement.remove();
  },
  methods: {
    initScene() {
      const host = this.$refs.host;
      this.scene = new THREE.Scene();
      this.scene.background = new THREE.Color('#dcece5');
      this.scene.fog = new THREE.Fog('#dcece5', 28, 62);

      this.camera = new THREE.PerspectiveCamera(42, 1, 0.1, 120);
      this.camera.position.set(20, 15, 22);

      this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
      this.renderer.shadowMap.enabled = true;
      this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
      this.renderer.outputColorSpace = THREE.SRGBColorSpace;
      this.renderer.toneMapping = THREE.ACESFilmicToneMapping;
      this.renderer.toneMappingExposure = 1.08;
      this.renderer.domElement.style.position = 'absolute';
      this.renderer.domElement.style.inset = '0';
      this.renderer.domElement.style.zIndex = '0';
      this.renderer.domElement.style.display = 'block';
      this.renderer.domElement.style.width = '100%';
      this.renderer.domElement.style.height = '100%';
      host.appendChild(this.renderer.domElement);

      this.controls = new OrbitControls(this.camera, this.renderer.domElement);
      this.controls.enableDamping = true;
      this.controls.dampingFactor = 0.06;
      this.controls.target.set(0, 1.6, 0);
      this.controls.minDistance = 9;
      this.controls.maxDistance = 46;
      this.controls.maxPolarAngle = Math.PI / 2.08;
      this.controls.autoRotateSpeed = 0.65;

      this.addLights();
      this.buildGround();
      this.buildGreenhouse();
      this.buildCrops();

      this.markerGroup = new THREE.Group();
      this.scene.add(this.markerGroup);
      this.markerMap = new Map();
      this.updateMarkers();
      this.updateSelection();

      this.raycaster = new THREE.Raycaster();
      this.pointer = new THREE.Vector2();
      this.pointerDown = { x: 0, y: 0 };
      this.renderer.domElement.addEventListener('pointerdown', this.onPointerDown);
      this.renderer.domElement.addEventListener('pointerup', this.onPointerUp);

      this.resizeObserver = new ResizeObserver(() => this.resize());
      this.resizeObserver.observe(host);
      this.resize();
      this.animate();
    },
    addLights() {
      const hemisphere = new THREE.HemisphereLight('#f4fff8', '#54705d', 2.1);
      this.scene.add(hemisphere);

      const sun = new THREE.DirectionalLight('#fff4d6', 3.2);
      sun.position.set(-12, 24, 10);
      sun.castShadow = true;
      sun.shadow.mapSize.set(2048, 2048);
      sun.shadow.camera.left = -24;
      sun.shadow.camera.right = 24;
      sun.shadow.camera.top = 24;
      sun.shadow.camera.bottom = -24;
      sun.shadow.camera.near = 1;
      sun.shadow.camera.far = 60;
      this.scene.add(sun);

      const fill = new THREE.DirectionalLight('#b9e4d4', 1.1);
      fill.position.set(16, 10, -14);
      this.scene.add(fill);
    },
    buildGround() {
      const ground = new THREE.Mesh(
        new THREE.PlaneGeometry(70, 60),
        new THREE.MeshStandardMaterial({ color: '#a9c4af', roughness: 1 })
      );
      ground.rotation.x = -Math.PI / 2;
      ground.position.y = -0.08;
      ground.receiveShadow = true;
      this.scene.add(ground);

      const apron = new THREE.Mesh(
        new THREE.BoxGeometry(24, 0.18, 16),
        new THREE.MeshStandardMaterial({ color: '#d7dfd4', roughness: 0.95 })
      );
      apron.position.y = 0.02;
      apron.receiveShadow = true;
      this.scene.add(apron);

      const path = new THREE.Mesh(
        new THREE.BoxGeometry(2.2, 0.05, 15.2),
        new THREE.MeshStandardMaterial({ color: '#eef1e7', roughness: 1 })
      );
      path.position.set(0, 0.13, 0);
      path.receiveShadow = true;
      this.scene.add(path);

      const grid = new THREE.GridHelper(60, 30, '#8fae9a', '#b6cdbc');
      grid.position.y = -0.05;
      grid.material.transparent = true;
      grid.material.opacity = 0.18;
      this.scene.add(grid);
    },
    buildGreenhouse() {
      const frameMaterial = new THREE.MeshStandardMaterial({ color: '#dce8e1', metalness: 0.72, roughness: 0.3 });
      const glassMaterial = new THREE.MeshPhongMaterial({
        color: '#b9e3d5',
        transparent: true,
        opacity: 0.16,
        shininess: 90,
        depthWrite: false,
        side: THREE.DoubleSide
      });

      const postXs = [-10, -5, 0, 5, 10];
      const postZs = [-6, 0, 6];
      postXs.forEach((x) => {
        postZs.forEach((z) => this.addBeam(x, 0.15, z, x, 4.6, z, 0.07, frameMaterial));
      });

      [-6, 0, 6].forEach((z) => {
        this.addBeam(-10, 4.6, z, 0, 7, z, 0.07, frameMaterial);
        this.addBeam(0, 7, z, 10, 4.6, z, 0.07, frameMaterial);
        this.addBeam(-10, 4.6, z, 10, 4.6, z, 0.06, frameMaterial);
      });

      [-10, 10].forEach((x) => {
        this.addBeam(x, 4.6, -6, x, 4.6, 6, 0.06, frameMaterial);
        this.addBeam(x, 0.2, -6, x, 0.2, 6, 0.05, frameMaterial);
      });

      [-10, 10].forEach((x) => {
        const wall = new THREE.Mesh(new THREE.PlaneGeometry(12, 4.4), glassMaterial);
        wall.rotation.y = Math.PI / 2;
        wall.position.set(x, 2.4, 0);
        this.scene.add(wall);
      });

      [-6, 6].forEach((z) => {
        const wall = new THREE.Mesh(new THREE.PlaneGeometry(20, 4.4), glassMaterial);
        wall.position.set(0, 2.4, z);
        this.scene.add(wall);
      });

      this.roofPanels = [];
      [-1, 1].forEach((side) => {
        const pivot = new THREE.Group();
        pivot.position.set(side * 10, 4.6, 0);
        const roof = new THREE.Mesh(new THREE.BoxGeometry(10.6, 0.05, 12.2), glassMaterial);
        roof.position.x = side * -5.3;
        pivot.add(roof);
        this.scene.add(pivot);
        this.roofPanels.push({ pivot, side });
      });
      this.updateRoof(0);

      const doorMaterial = new THREE.MeshStandardMaterial({ color: '#7fae97', roughness: 0.65 });
      const door = new THREE.Mesh(new THREE.BoxGeometry(2.2, 3.2, 0.08), doorMaterial);
      door.position.set(0, 1.75, 6.04);
      this.scene.add(door);
    },
    buildCrops() {
      const planterMaterial = new THREE.MeshStandardMaterial({ color: '#8b6f4e', roughness: 0.95 });
      const plantMaterial = new THREE.MeshStandardMaterial({ color: '#4f8b55', roughness: 0.85 });
      const plantGeometry = new THREE.IcosahedronGeometry(0.38, 0);
      const plants = new THREE.InstancedMesh(plantGeometry, plantMaterial, 42);
      plants.castShadow = true;
      plants.receiveShadow = true;
      const matrix = new THREE.Matrix4();
      const quaternion = new THREE.Quaternion();
      const scale = new THREE.Vector3(1, 1.45, 1);
      let index = 0;

      [-7.5, -4.5, -1.8, 1.8, 4.5, 7.5].forEach((x, rowIndex) => {
        const planter = new THREE.Mesh(new THREE.BoxGeometry(2, 0.35, 10.4), planterMaterial);
        planter.position.set(x, 0.28, 0);
        planter.castShadow = true;
        planter.receiveShadow = true;
        this.scene.add(planter);

        for (let z = -4.5; z <= 4.5; z += 1.5) {
          const position = new THREE.Vector3(x, 0.82 + ((rowIndex + index) % 3) * 0.035, z);
          matrix.compose(position, quaternion, scale);
          plants.setMatrixAt(index, matrix);
          index += 1;
        }
      });
      this.scene.add(plants);
    },
    updateMarkers() {
      if (!this.markerGroup) return;
      this.disposeObject(this.markerGroup);
      this.markerGroup.clear();
      this.markerMap.clear();

      this.devices.slice(0, 24).forEach((device, index) => {
        const marker = this.createMarker(device, index);
        this.markerGroup.add(marker);
        this.markerMap.set(device.deviceKey, marker);
      });
      this.updateSelection();
    },
    createMarker(device, index) {
      const group = new THREE.Group();
      group.userData.deviceKey = device.deviceKey;
      const column = index % 6;
      const row = Math.floor(index / 6) % 4;
      group.position.set(-7.5 + column * 3, 0.15, -4.2 + row * 2.8);

      const pole = new THREE.Mesh(
        new THREE.CylinderGeometry(0.035, 0.035, 1.45, 8),
        new THREE.MeshStandardMaterial({ color: '#648174', metalness: 0.55, roughness: 0.35 })
      );
      pole.position.y = 0.72;
      group.add(pole);

      const orb = new THREE.Mesh(
        new THREE.SphereGeometry(0.17, 18, 18),
        new THREE.MeshStandardMaterial({ color: '#45b9ad', emissive: '#1c756b', emissiveIntensity: 0.45 })
      );
      orb.position.y = 1.5;
      orb.userData.isOrb = true;
      group.add(orb);

      const ring = new THREE.Mesh(
        new THREE.TorusGeometry(0.34, 0.025, 8, 32),
        new THREE.MeshBasicMaterial({ color: '#7ce0d2', transparent: true, opacity: 0.8 })
      );
      ring.rotation.x = Math.PI / 2;
      ring.position.y = 1.5;
      ring.userData.isRing = true;
      group.add(ring);

      const halo = new THREE.Mesh(
        new THREE.RingGeometry(0.28, 0.52, 32),
        new THREE.MeshBasicMaterial({ color: '#8be7d8', transparent: true, opacity: 0.18, side: THREE.DoubleSide })
      );
      halo.rotation.x = -Math.PI / 2;
      halo.position.y = 0.02;
      group.add(halo);
      return group;
    },
    updateSelection() {
      if (!this.markerMap) return;
      this.markerMap.forEach((marker, key) => {
        const selected = key === this.selectedKey;
        const orb = marker.children.find((child) => child.userData.isOrb);
        const ring = marker.children.find((child) => child.userData.isRing);
        if (orb) {
          orb.material.color.set(selected ? '#d9f99d' : '#45b9ad');
          orb.material.emissive.set(selected ? '#7a9d35' : '#1c756b');
          orb.scale.setScalar(selected ? 1.3 : 1);
        }
        if (ring) {
          ring.material.color.set(selected ? '#d9f99d' : '#7ce0d2');
          ring.material.opacity = selected ? 1 : 0.65;
        }
      });
    },
    addBeam(x1, y1, z1, x2, y2, z2, radius, material) {
      const start = new THREE.Vector3(x1, y1, z1);
      const end = new THREE.Vector3(x2, y2, z2);
      const direction = new THREE.Vector3().subVectors(end, start);
      const beam = new THREE.Mesh(new THREE.CylinderGeometry(radius, radius, direction.length(), 8), material);
      beam.position.copy(start).add(end).multiplyScalar(0.5);
      beam.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), direction.normalize());
      beam.castShadow = true;
      this.scene.add(beam);
    },
    onPointerDown(event) {
      this.pointerDown = { x: event.clientX, y: event.clientY };
    },
    onPointerUp(event) {
      if (Math.hypot(event.clientX - this.pointerDown.x, event.clientY - this.pointerDown.y) > 5) return;
      const rect = this.renderer.domElement.getBoundingClientRect();
      this.pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1;
      this.pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1;
      this.raycaster.setFromCamera(this.pointer, this.camera);
      const hits = this.raycaster.intersectObjects(this.markerGroup.children, true);
      if (!hits.length) return;
      let object = hits[0].object;
      while (object && !object.userData.deviceKey) object = object.parent;
      if (object?.userData.deviceKey) this.$emit('select', object.userData.deviceKey);
    },
    resetView() {
      this.camera.position.set(20, 15, 22);
      this.controls.target.set(0, 1.6, 0);
      this.controls.update();
    },
    updateRoof(progress) {
      if (!this.roofPanels) return;
      const closedAngle = Math.atan2(2.4, 10);
      const openAngle = 1.05;
      this.roofPanels.forEach(({ pivot, side }) => {
        const angle =
          side === -1
            ? closedAngle + (openAngle - closedAngle) * progress
            : -closedAngle - (openAngle - closedAngle) * progress;
        pivot.rotation.z = angle;
      });
    },
    resize() {
      if (!this.renderer) return;
      const host = this.$refs.host;
      const width = host.clientWidth;
      const height = host.clientHeight;
      if (!width || !height) return;
      this.camera.aspect = width / height;
      this.camera.updateProjectionMatrix();
      this.renderer.setSize(width, height, false);
    },
    animate() {
      this.animationFrame = requestAnimationFrame(this.animate);
      const target = this.roofOpen ? 1 : 0;
      this.roofProgress += (target - this.roofProgress) * 0.075;
      if (Math.abs(target - this.roofProgress) < 0.001) this.roofProgress = target;
      this.updateRoof(this.roofProgress);
      const time = performance.now() * 0.001;
      this.markerMap?.forEach((marker, key) => {
        const ring = marker.children.find((child) => child.userData.isRing);
        if (ring) {
          const pulse = key === this.selectedKey ? 1.1 + Math.sin(time * 2.4) * 0.12 : 1;
          ring.scale.setScalar(pulse);
          ring.rotation.z = time * 0.35;
        }
      });
      this.controls.update();
      this.renderer.render(this.scene, this.camera);
    },
    disposeObject(root) {
      if (!root) return;
      root.traverse((object) => {
        object.geometry?.dispose();
        const materials = Array.isArray(object.material) ? object.material : [object.material];
        materials.forEach((material) => {
          if (!material) return;
          material.map?.dispose();
          material.dispose();
        });
      });
    }
  }
};
</script>

<style scoped>
.scene-host {
  position: relative;
  width: 100%;
  height: 560px;
  min-height: 0;
  overflow: hidden;
  border-radius: 14px;
  background: #dcece5;
}

.scene-host canvas {
  position: absolute;
  z-index: 0;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
}

.scene-fallback {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.scene-status,
.scene-controls,
.scene-legend,
.scene-popup {
  position: absolute;
  z-index: 2;
}

.scene-popup {
  right: 18px;
  bottom: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 10px 28px rgba(31, 73, 55, 0.12);
  backdrop-filter: blur(12px);
}

.popup-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 4px;
}

.popup-copy strong {
  max-width: 180px;
  overflow: hidden;
  color: #315846;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.popup-copy span {
  max-width: 180px;
  overflow: hidden;
  color: #91a198;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.scene-popup button {
  display: flex;
  height: 34px;
  flex: 0 0 auto;
  align-items: center;
  gap: 5px;
  padding: 0 11px;
  border: 0;
  border-radius: 8px;
  color: #fff;
  background: var(--color-primary);
  font-size: 10px;
  cursor: pointer;
}

.scene-popup button:disabled {
  opacity: 0.6;
  cursor: wait;
}

.scene-status {
  top: 18px;
  left: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 12px;
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 20px;
  color: #355c4b;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(10px);
  font-size: 11px;
}

.scene-controls {
  top: 18px;
  right: 18px;
  display: flex;
  gap: 8px;
}

.scene-controls button {
  display: flex;
  width: 36px;
  height: 36px;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 9px;
  color: #466b5b;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(10px);
  cursor: pointer;
}

.scene-controls button:hover,
.scene-controls button.active {
  color: #fff;
  background: var(--color-primary);
}

.scene-legend {
  bottom: 18px;
  left: 18px;
  display: flex;
  gap: 16px;
  padding: 9px 12px;
  border-radius: 9px;
  color: #5e776b;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(10px);
  font-size: 10px;
}

.scene-legend span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.legend-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.legend-dot.normal {
  background: #45b9ad;
}

.legend-dot.selected {
  background: #a3c64b;
}

@media (max-width: 700px) {
  .scene-host {
    height: 420px;
  }
}
</style>
