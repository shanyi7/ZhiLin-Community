import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus';

const routes = [
    {
        path: '/',
        redirect: '/user/welcome'
    },
    {
        path: '/user/welcome',
        name: 'welcome',
        component: () => import('@/views/Home/WelcomeView.vue'),
        meta: { title: '欢迎来到社区' }
    },
    {
        path: '/user/login',
        name: 'login',
        component: () => import('../views/Login/LoginView.vue'),
        meta: { title: '用户登录' }
    },
    {
        path: '/user/register',
        name: 'register',
        component: () => import('../views/Login/RegisterView.vue'),
        meta: { title: '用户注册' }
    },
    {
        path: '/user/reset',
        name: 'reset',
        component: () => import('../views/Login/ResetView.vue'),
        meta: { title: '重置密码' }
    },
    {
        path: '/user/reset-password',
        name: 'reset-password',
        component: () => import('../views/Login/PasswordView.vue'),
        meta: { title: '修改密码' }
    },
    {
        path: '/hub',
        redirect: '/hub/initial',
        component: () => import('@/views/HubView.vue'),
        meta: {
            requiresAuth: true,
            title: '社区中心'
        },
        children: [
            {
                path: '/hub/initial',
                name: 'initial',
                component: () => import('@/views/Home/InitialView.vue'),
                meta: {
                    requiresAuth: true,
                    title: '社区首页'
                },
                redirect: { name: 'FollowedPosts' },
                children: [
                    {
                        path: '',
                        name: 'FollowedPosts',
                        component: () => import('@/components/posts/PostList.vue'),
                        meta: {
                            tab: 'followed',
                            title: '关注的内容'
                        }
                    },
                    {
                        path: 'recommend',
                        name: 'RecommendPosts',
                        component: () => import('@/components/posts/RecommendPosts.vue'),
                        meta: {
                            tab: 'recommend',
                            title: '推荐内容'
                        }
                    },
                    {
                        path: 'hot',
                        name: 'HotPosts',
                        component: () => import('@/components/posts/HotPosts.vue'),
                        meta: {
                            tab: 'hot',
                            title: '热门内容'
                        }
                    }
                ]
            },
            {
                path: '/hub/dynamics',
                name: 'dynamics',
                component: () => import('@/views/Home/HubDynamics.vue'),
                meta: {
                    requiresAuth: true,
                    title: '社区动态'
                }
            },
            {
                path: '/post/:id',
                name: 'PostDetail',
                component: () => import('@/components/posts/PostDetail.vue'),
                meta: {
                    requiresAuth: true,
                    title: '帖子详情'
                }
            },
            {
                path: '/hub/shopping',
                name: 'shopping',
                component: () => import('@/components/tips/ComingSoon.vue'),
                meta: {
                    requiresAuth: true,
                    title: '社区商城'
                }
            },
            {
                path: '/hub/events',
                name: 'events',
                component: () => import('@/components/tips/ComingSoon.vue'),
                meta: {
                    requiresAuth: true,
                    title: '社区活动'
                }
            },
            {
                path: '/hub/help',
                name: 'help',
                component: () => import('@/components/tips/ComingSoon.vue'),
                meta: {
                    requiresAuth: true,
                    title: '帮助中心'
                }
            },
            {
                path: '/hub/feedback',
                name: 'feedback',
                component: () => import('@/components/tips/ComingSoon.vue'),
                meta: {
                    requiresAuth: true,
                    title: '意见反馈'
                }
            },
            {
                path: '/hub/news',
                name: 'news',
                component: () => import('@/views/Home/HubNewsView.vue'),
                meta: {
                    requiresAuth: true,
                    title: '社区新闻'
                }
            },
            {
                path: '/hub/news/:id',
                component: () => import('@/components/news/NewsDetail.vue'),
                meta: {
                    requiresAuth: true,
                    title: '新闻详情'
                }
            },
            {
                path: '/hub/profile/:chatNumber',
                name: 'UserProfile',
                meta: {
                    requiresAuth: true,
                    title: '用户主页'
                },
                component: () => import('@/views/Profile/UserProfile.vue'),
                redirect: { name: 'UserProfileDetails' },
                children: [
                    {
                        path: '',
                        name: 'UserProfileDetails',
                        component: () => import('@/views/Profile/UserProfileDetails.vue'),
                        meta: {
                            tab: 'profile',
                            title: '个人资料'
                        }
                    },
                    {
                        path: 'posts',
                        name: 'UserPosts',
                        component: () => import('@/views/Profile/UserPosts.vue'),
                        meta: {
                            tab: 'posts',
                            title: '我的帖子'
                        }
                    },
                    {
                        path: 'activities',
                        name: 'UserActivities',
                        component: () => import('@/views/Profile/UserActivities.vue'),
                        meta: {
                            tab: 'activities',
                            title: '我的活动'
                        }
                    },
                    {
                        path: 'followers',
                        name: 'UserFollowers',
                        component: () => import('@/views/Profile/UserFollowers.vue'),
                        meta: {
                            tab: 'followers',
                            title: '我的粉丝'
                        }
                    },
                    {
                        path: 'collections',
                        name: 'UserCollections',
                        component: () => import('@/views/Profile/UserCollections.vue'),
                        meta: {
                            tab: 'collections',
                            title: '我的收藏'
                        }
                    },
                    {
                        path: 'following',
                        name: 'UserFollowing',
                        component: () => import('@/views/Profile/UserFollowing.vue'),
                        meta: {
                            tab: 'following',
                            title: '我的关注'
                        }
                    }
                ]
            },
            {
                path: '/hub/profile/edit',
                name: 'editProfile',
                component: () => import('@/views/Profile/UserProfileEdit.vue'),
                meta: {
                    requiresAuth: true,
                    title: '编辑资料'
                }
            },
            {
                path: '/hub/settings',
                name: 'AccountSettings',
                component: () => import('@/views/Setting/AccountSettings.vue'),
                meta: {
                    requiresAuth: true,
                    title: '账户设置'
                }
            },
            {
                path: '/hub/message/:chatNumber',
                name: 'MessageCenter',
                component: () => import('@/views/Message/MessageView.vue'),
                meta: {
                    requiresAuth: true,
                    title: '消息中心'
                },
                children: [{
                    path: 'whisper',
                    name: 'Whisper',
                    component: () => import('@/views/Message/WhisperView.vue'),
                    meta: {
                        tab: 'whisper',
                        title: '私信消息'
                    }
                },
                {
                    path: 'interaction',
                    name: 'Interaction',
                    component: () => import('@/views/Message/InteractionView.vue'),
                    meta: {
                        tab: 'interaction',
                        title: '互动消息'
                    }
                },
                {
                    path: 'likes',
                    name: 'Likes',
                    component: () => import('@/views/Message/LikeSumView.vue'),
                    meta: {
                        tab: 'likes',
                        title: '点赞消息'
                    }
                },
                {
                    path: 'system',
                    name: 'System',
                    component: () => import('@/views/Message/NotificationsView.vue'),
                    meta: {
                        tab: 'system',
                        title: '系统通知'
                    }
                }]
            },
        ]
    },
]

const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes
})

router.beforeEach((to, from, next) => {
    // 设置页面标题
    if (to.meta.title) {
        document.title = `${to.meta.title} | 社区平台`
    } else {
        document.title = '社区平台' // 默认标题
    }

    // 登录验证逻辑
    const publicPages = ['/user/welcome', '/user/login', '/user/register', '/user/reset'];
    const authRequired = to.matched.some(record => record.meta?.requiresAuth);
    const loggedIn = localStorage.getItem('token') !== null;

    if (!publicPages.includes(to.path) && authRequired && !loggedIn) {
        ElMessage({
            message: '请先登录',
            type: 'warning'
        });
        next('/user/login');
    } else {
        next();
    }
});

export default router