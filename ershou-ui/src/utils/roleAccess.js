export const ROLE_ADMIN = 'admin'
export const ROLE_OPERATOR = 'common'
export const ROLE_FRONT_USER = 'user'

export function hasRole(roles, role) {
  return Array.isArray(roles) && roles.includes(role)
}

export function isSuperAdmin(roles) {
  return hasRole(roles, ROLE_ADMIN)
}

export function isOperator(roles) {
  return hasRole(roles, ROLE_OPERATOR)
}

export function isFrontUser(roles) {
  return hasRole(roles, ROLE_FRONT_USER)
}

export function isFrontPath(path) {
  return path === '/front' || path.startsWith('/front/')
}

export function isBackendPath(path) {
  return !isFrontPath(path) && path !== '/login' && path !== '/register' && path !== '/404' && path !== '/401'
}

export function getRoleHomePath(roles) {
  if (isFrontUser(roles) && !isSuperAdmin(roles)) {
    return '/front/home'
  }
  return '/'
}

export function normalizeRoleRedirect(path, roles) {
  if (!path || isSuperAdmin(roles)) {
    return path || getRoleHomePath(roles)
  }
  if (isOperator(roles) && isFrontPath(path)) {
    return '/'
  }
  if (isFrontUser(roles) && isBackendPath(path)) {
    return '/front/home'
  }
  return path
}
