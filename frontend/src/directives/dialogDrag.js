// 仅增强拖拽体验，业务校验与权限仍由组件和路由守卫负责。
export default {
  bind(el) {
    const header = el.querySelector('.el-dialog__header');
    const dialog = el.querySelector('.el-dialog');
    if (!header || !dialog) {
      return;
    }
    header.style.cursor = 'move';
    header.onmousedown = (event) => {
      if (event.button !== 0) {
        return;
      }
      const startX = event.clientX;
      const startY = event.clientY;
      const startLeft = dialog.offsetLeft;
      const startTop = dialog.offsetTop;
      document.onmousemove = (moveEvent) => {
        dialog.style.left = `${startLeft + moveEvent.clientX - startX}px`;
        dialog.style.top = `${startTop + moveEvent.clientY - startY}px`;
      };
      document.onmouseup = () => {
        document.onmousemove = null;
        document.onmouseup = null;
      };
    };
  },
  unbind(el) {
    const header = el.querySelector('.el-dialog__header');
    if (header) {
      header.onmousedown = null;
    }
    document.onmousemove = null;
    document.onmouseup = null;
  }
};
