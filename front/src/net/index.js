
import axios from "axios";
import { ElMessage } from "element-plus";

// 定义默认的错误处理函数，接收错误对象以便获取详细信息
const defaultError = (err) => ElMessage.error('post请求失败')

// 定义默认的失败处理函数
const defaultFailure = (message) => ElMessage.warning(message)

function post(url, data, success, failure = defaultFailure, error = defaultError) {
    axios.post(url, data, {
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        withCredentials: true
    })
        .then(({ data }) => {
            if (data.success) {
                success(data.message, data.status);
            } else {
                failure(data.message, data.status);
            }
        })
        .catch(error)

}

function get(url, success, failure = defaultFailure, error = defaultError) {
    axios.get(url, {
        withCredentials: true
    }).then(({ data }) => {
            if (data.success) {
                success(data.message, data.status);
            } else {
                failure(data.message, data.status);
            }
        })
        .catch(error)
}

export { get, post };