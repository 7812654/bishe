import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router/index.js'
import 'element-plus/dist/index.css'
import axios from "axios";
import './assets/global.css'

const app = createApp(App)
axios.defaults.baseURL = 'http://localhost:8080'
// 配置 axios 携带 Cookie（跨域场景必需）
axios.defaults.withCredentials = true
// axios.get('http://your-api-url')
//     .then(response => {
//         console.log(response.data);
//     })
//     .catch(error => {
//         console.error(error);
//     });



app.use(createPinia())
app.use(router)

app.mount('#app')