import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [

    {
      path: '/',
      name: 'Welcome',
      component: () => import('@/components/Welcome/Welcome.vue'),
      children: [
        {
          path: '',
          name: 'Home',
          component: () => import('@/components/Welcome/Login.vue')
        }, {
          path: 'register',
          name: 'register',
          component: () => import('@/components/Welcome/Register.vue')
        }
      ]
    },
    {
      path: '/index',
      name: 'index',
      component: () => import('@/views/Index.vue'),

    },
    {
      path:'/ForgetPassword',
      name:'ForgetPassword',
      component: () => import('@/components/Welcome/ForgetPassword.vue')
    },
    {
      path:'/Merchant',
      name:'Merchant',
      component: () => import('@/components/Merchant/MerchantHome.vue'),
      children:[
        {
          path:'',
          name:'Picture',
          component: () => import('@/components/Merchant/Picture.vue')
        },{
          path:'/RoomManagement',
          name:'RoomManagement',
          component: () => import('@/components/Merchant/RoomManagement.vue')
        },
      ]
    },
    {
      path:'/User',
      name:'User',
      component: () => import('@/components/User/UserHome.vue')
    },
    {
      path:'/Admin',
      name:'Admin',
      component: () => import('@/components/Admin/AdminHome.vue')
    }








  ]

})

export default router