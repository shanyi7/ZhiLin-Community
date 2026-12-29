import { createRouter, createWebHistory } from "vue-router";
import { ElMessage } from "element-plus";

const routes = [
  {
    path: "/",
    redirect: "/system/login",
    // breadcrumb: false,
  },
  {
    path: "/system/login", // 管理员登录页面
    name: "login",
    meta: { title: "后台管理系统登录" },
    component: () => import("../views/Login/LoginView.vue"),
  },
  {
    path: "/admin",
    name: "admin",
    component: () => import("../views/SystemView.vue"),
    redirect: "/dashboard",

    children: [
      {
        path: "/dashboard", // 管理端首页
        name: "dashboard",
        component: () => import("../views/DashBoard.vue"),
        meta: { title: "首页", requiresAuth: true },
      },
      {
        path: "/system",
        redirect: "/system/user",
        meta: { title: "系统信息管理" },
        children: [
          {
            path: "/system/user", // 用户管理页面
            name: "user",
            redirect: "/system/user/account",
            meta: { title: "用户管理", requiresAuth: true },
            children: [
              {
                path: "/system/user/account", // 用户角色管理页面
                name: "role",
                component: () => import("../views/UserInfo/AccountView.vue"),
                meta: { title: "账号基础信息管理", requiresAuth: true },
              },
              {
                path: "/system/user/info", // 用户角色管理页面
                name: "info",
                component: () => import("../views/UserInfo/InfoView.vue"),
                meta: { title: "个人详细信息管理", requiresAuth: true },
              },
            ],
          },
          {
            path: "/system/events", // 活动管理页面
            name: "events",
            redirect: "/system/events/history",
            meta: { title: "活动管理", requiresAuth: true },
            children: [
              {
                path: "/system/events/history", // 活动历史页面
                name: "history",
                component: () => import("../views/Events/HistoryView.vue"),
                meta: { title: "历史活动", requiresAuth: true },
              },
              {
                path: "/system/events/pending", // 待审核活动页面
                name: "pending",
                component: () => import("../views/Events/PendingView.vue"),
                meta: { title: "待审核活动", requiresAuth: true },
              },
            ],
          },
          {
            path: "/system/notice", // 公告管理页面
            name: "notice",
            component: () => import("../views/Notice/NotifyView.vue"),
            meta: { title: "公告管理", requiresAuth: true },
          },
          {
            path: "/system/shop", // 商品管理页面
            name: "shop",
            component: () => import("../views/Market/ShopView.vue"),
            meta: { title: "商城商品管理", requiresAuth: true },
          },
        ],
      },
      {
        path: "/report", // 数据统计页面
        redirect: "/report/data/posts",
        meta: { title: "系统基础数据管理", requiresAuth: true },
        children: [
          {
            path: "/report/data", // 数据统计页面
            name: "data",
            redirect: "/report/data/posts",
            meta: { title: "社区数据统计", requiresAuth: true },
            children: [
              {
                path: "/report/data/posts", // 数据统计页面
                name: "posts",
                component: () => import("../views/DataInfo/PostsView.vue"),
                meta: { title: "社区话题", requiresAuth: true },
              },
              {
                path: "/report/data/comments", // 数据统计页面
                name: "comments",
                component: () => import("../views/DataInfo/CommentsView.vue"),
                meta: { title: "评论回复", requiresAuth: true },
              },
              {
                path: "/report/data/messages", // 数据统计页面
                name: "messages",
                component: () => import("../views/DataInfo/MessagesView.vue"),
                meta: { title: "聊天私信", requiresAuth: true },
              },
            ],
          },
          {
            path: "/report/feedback", // 反馈信息页面
            name: "feedback",
            component: () => import("../views/DataInfo/FeedbackView.vue"),
            meta: { title: "意见反馈管理", requiresAuth: true },
          },
        ],
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    redirect: () =>
      localStorage.getItem("isLoggedIn") === "true" && Boolean(localStorage.getItem("token"))
        ? "/dashboard"
        : "/system/login",
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} · 知趣管理后台`;
  } else {
    document.title = "知趣管理后台";
  }
  const publicPages = ["/system/login"]; // 公共页面路径
  const authRequired = to.matched.some((record) => record.meta?.requiresAuth);
  const loggedIn =
    localStorage.getItem("isLoggedIn") === "true" && Boolean(localStorage.getItem("token"));

  if (to.path === "/system/login" && loggedIn) {
    next("/dashboard");
    return;
  }

  if (!publicPages.includes(to.path) && authRequired && !loggedIn) {
    ElMessage({
      message: "请先登录",
      type: "warning",
    });
    next("/system/login");
  } else {
    next();
  }
});

export default router;
