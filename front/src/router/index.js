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
      path: '/ForgetPassword',
      name: 'ForgetPassword',
      component: () => import('@/components/Welcome/ForgetPassword.vue')
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('@/components/Admin/AdminHome.vue'),
      children: [
        {
          path: '',
          name: 'Picture',
          component: () => import('@/components/Admin/Picture.vue')
        }, {
          path: '/RoomManagement',
          name: 'RoomManagement',
          component: () => import('@/components/Admin/RoomManagement.vue')
        },
        {
          path: '/EventVenueManagement',
          name: 'EventVenueManagement',
          component: () => import('@/components/Admin/EventVenueManagement.vue')
        },
        {
          path: '/EventAnnouncement',
          name: 'EventAnnouncement',
          component: () => import('@/components/Admin/EventAnnouncement.vue')
        },
        {
          path: '/CompetitionScheduling',
          name: 'CompetitionScheduling',
          component: () => import('@/components/Admin/CompetitionScheduling.vue')
        },
        {
          path: '/solo',
          name: 'solo',
          component: () => import('@/components/Admin/solo.vue')
        },
        {
          path: '/team',
          name: 'team',
          component: () => import('@/components/Admin/team.vue')
        },
        {
          path: '/solo-schedule/:id',
          name: 'SoloSchedule',
          component: () => import('@/components/Admin/SoloSchedule.vue'),
          props: true
        },
        {
          path: '/team-schedule/:id',
          name: 'TeamSchedule',
          component: () => import('@/components/Admin/TeamSchedule.vue'),
          props: true
        }
      ]
    },
    {
      path: '/User',
      name: 'User',
      component: () => import('@/components/User/UserHome.vue'),
      children: [
        {
          path: '',
          name: 'userPicture',
          component: () => import('@/components/User/userPicture.vue')
        },
        {
          path: '/userEventVenueManagement',
          name: 'userEventVenueManagement',
          component: () => import('@/components/User/userEventVenueManagement.vue')
        }
        ,
        {
          path: '/userEventAnnouncement',
          name: 'userEventAnnouncement',
          component: () => import('@/components/User/userEventAnnouncement.vue')
        },
        {
          path: '/userSolo',
          name: 'userSolo',
          component: () => import('@/components/User/userSolo.vue')
        },
        {
          path: '/userTeam',
          name: 'userTeam',
          component: () => import('@/components/User/userTeam.vue')
        }
      ]
    },
    {
      path: '/test',
      name: 'test',
      component: () => import('@/components/Welcome/test.vue')
    }






  ]

})

export default router