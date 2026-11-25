import request from '@/utils/request'

/** 获取角色列表(分页) */
export function getRoleList(params) {
  return request({ url: '/api/role', method: 'get', params })
}

/** 获取全部启用角色(下拉选择用) */
export function getAllRoles() {
  return request({ url: '/api/role/all', method: 'get' })
}

/** 新增角色 */
export function addRole(data) {
  return request({ url: '/api/role', method: 'post', data })
}

/** 修改角色 */
export function updateRole(data) {
  return request({ url: '/api/role', method: 'put', data })
}

/** 删除角色 */
export function deleteRole(id) {
  return request({ url: '/api/role/' + id, method: 'delete' })
}

/** 分配菜单权限 */
export function assignMenus(data) {
  return request({ url: '/api/role/assignMenus', method: 'post', data })
}

/** 获取角色已分配的菜单ID */
export function getRoleMenuIds(roleId) {
  return request({ url: '/api/role/menuIds/' + roleId, method: 'get' })
}
