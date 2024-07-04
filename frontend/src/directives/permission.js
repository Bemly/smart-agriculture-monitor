const CLICK_EVENT = '__permissionClick__';

function applyPermission(el, binding, vnode) {
  const store = vnode.context.$store;
  const allowed = store.getters['permission/hasPermission'](binding.value);
  const clickHandler = el[CLICK_EVENT];

  if (allowed && clickHandler) {
    el.removeEventListener('click', clickHandler, true);
    delete el[CLICK_EVENT];
  } else if (!allowed && !clickHandler) {
    const handler = (event) => {
      event.preventDefault();
      event.stopImmediatePropagation();
      vnode.context.$message.warning('当前账号没有该操作权限');
    };
    el[CLICK_EVENT] = handler;
    el.addEventListener('click', handler, true);
  }

  if ('disabled' in el) {
    el.disabled = !allowed;
  } else {
    el.setAttribute('aria-disabled', String(!allowed));
  }
  el.classList.toggle('permission-disabled', !allowed);
}

// 权限异步加载后自动刷新按钮状态，避免首次绑定被永久禁用。
export default {
  bind(el, binding, vnode) {
    applyPermission(el, binding, vnode);
    el.__permissionUnwatch = vnode.context.$store.watch(
      (state) => state.permission.permissions,
      () => applyPermission(el, binding, vnode),
      { deep: true }
    );
  },
  componentUpdated: applyPermission,
  unbind(el) {
    el.__permissionUnwatch?.();
    if (el[CLICK_EVENT]) {
      el.removeEventListener('click', el[CLICK_EVENT], true);
      delete el[CLICK_EVENT];
    }
    delete el.__permissionUnwatch;
  }
};
