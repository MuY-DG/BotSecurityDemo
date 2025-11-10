/**
 * 系统管理路由配置
 */

export default {
    path: '/system',
    name: 'System',
    redirect: '/system/user/user-manage',
    meta: {
        title: '系统管理',
        icon: 'i-ep-setting',
        order: 99
    },
    children: [
        {
            path: 'user/user-manage',
            name: 'UserManage',
            component: () => import('@/views/system/user/user-manage.vue'),
            meta: {
                title: '用户管理',
                icon: 'i-ep-user',
                keepAlive: true
            }
        },
        {
            path: 'role/role-manage',
            name: 'RoleManage',
            component: () => import('@/views/system/role/role-manage.vue'),
            meta: {
                title: '角色管理',
                icon: 'i-ep-user-filled',
                keepAlive: true
            }
        },
        {
            path: 'menu/permission-manage',
            name: 'PermissionManage',
            component: () => import('@/views/system/menu/permission-manage.vue'),
            meta: {
                title: '权限管理',
                icon: 'i-ep-menu',
                keepAlive: true
            }
        }
    ]
}
