import request from '@/utils/request'

/** 获取菜单树(用于侧边栏展示) */
export function getMenuTree() {
  return request({ url: '/api/menu/tree', method: 'get' })
}

/** 获取所有菜单(平铺 + 树形，管理页面使用) */
export function getAllMenus() {
  return request({ url: '/api/menu/all', method: 'get' })
}

/** 新增菜单 */
export function addMenu(data) {
  return request({ url: '/api/menu', method: 'post', data })
}

/** 修改菜单 */
export function updateMenu(data) {
  return request({ url: '/api/menu', method: 'put', data })
}

/** 删除菜单 */
export function deleteMenu(id) {
  return request({ url: '/api/menu/' + id, method: 'delete' })
}
