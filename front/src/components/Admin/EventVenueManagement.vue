<template>
  <div class="card search-container" style="display: flex; justify-content: center; align-items: center; gap: 20px;">
    <el-input
        v-model="searchQuery"
        style="width: 350px"
        placeholder="请输入赛事场地名称查询"
        clearable
        @keyup.enter="searchVenues"
    >
      <template #prefix>
        <el-icon><Search/></el-icon>
      </template>
    </el-input>
    <el-button type="primary" :loading="searching" style="margin-left: 15px;"@click="searchVenues">
      <el-icon><Search /></el-icon>
      查询
    </el-button>
  </div>
  <!--添加赛事场地-->
  <div class="card" style="padding: 3px">
    <el-button @click="dialogFormVisible = true" type="primary"><el-icon><Edit /></el-icon>添加赛事场地</el-button>
    <el-dialog v-model="dialogFormVisible" title="添加赛事场地信息" width="650" >
      <el-form :model="form" :rules="rules" ref="refForm" >
        <!--1-->
        <el-form-item label="场地名称：" :label-width="formLabelWidth" style="font-weight: bold;" >
          <el-input v-model="form.name" autocomplete="off" />
        </el-form-item>
        <!--2-->
        <el-form-item label="场地类型：" :label-width="formLabelWidth" style="font-weight: bold;">
          <el-select v-model="form.type" placeholder="请选择场地类型">
            <el-option label="室内场地" value="室内场地"/>
            <el-option label="室外场地" value="室外场地" />
          </el-select>
        </el-form-item>
        <!--3 -->
        <el-form-item label="地理位置：" :label-width="formLabelWidth" style="font-weight: bold;">
          <!-- 新增省级选择框 -->
          <el-select
              v-model="form.province"
              placeholder="请选择省份"
              style="width: 240px; margin-right: 10px;"
              @change="loadCitiesByProvince"
          >
            <el-option value="" label="请选择省份" />
            <el-option v-for="province in provinces" :key="province.code" :label="province.name" :value="province.code" />
          </el-select>

          <!-- 原有城市选择框（改为动态加载） -->
          <el-select
              v-model="form.city"
              placeholder="请选择城市"
              style="width: 240px; margin-right: 10px;"
              @change="loadDistrictsByCity"
          >
            <el-option value="" label="请选择城市" />
            <el-option v-for="city in cities" :key="city.code" :label="city.name" :value="city.code" />
          </el-select>

          <!-- 原有区县选择框（改为动态加载） -->
          <el-select
              v-model="form.district"
              placeholder="请选择区"
              style="width: 240px"
          >
            <el-option value="" label="请选择区" />
            <el-option v-for="district in districts" :key="district.code" :label="district.name" :value="district.code" />
          </el-select>
        </el-form-item>
        <!--4-->
        <el-form-item label="详细地址：" :label-width="formLabelWidth" style="font-weight: bold;" >
          <el-input v-model="form.address" autocomplete="off" />
        </el-form-item>
        <!--5-->
        <el-form-item label="场地价格：" :label-width="formLabelWidth" style="font-weight: bold;" prop="price" >
          <el-input v-model="form.price" autocomplete="off" placeholder="单位：元（只需填数字即可）"/>
        </el-form-item>
        <!--6-->
        <el-form-item label="容纳人数：" :label-width="formLabelWidth" style="font-weight: bold;" prop="peopleNum">
          <el-input v-model="form.peopleNum" autocomplete="off" placeholder="（只需填数字即可）"/>
        </el-form-item>
        <!--7-->
        <el-form-item label="场地介绍：" :label-width="formLabelWidth" style="font-weight: bold;"  >
          <el-input v-model="form.commend" autocomplete="off" />
        </el-form-item>



        <!--8多选框 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 180px;">
          <div style="font-weight: bold;margin-bottom: 5px">请选择要添加的标签:</div>
          <br>&nbsp;&nbsp;场地设施:
          <div style="margin: 15px; display: flex; flex-wrap: wrap; gap: 10px;">
            <el-checkbox-group v-model="form.facilities" >
              <el-checkbox label="篮球架" border size="small" />
              <el-checkbox label="照明设备" border size="small" />
              <el-checkbox label="休息区" border size="small" />
              <el-checkbox label="计分牌" border size="small" />
            </el-checkbox-group>
          </div>
        </div>
        <!--9添加图片 -->
        <div class="divStyle" style="width: 550px;margin-left: 35px;height: 430px;">
          <div style="display: flex; align-items: center;">
            <el-button @click="openFileInput"  >添加场地照片</el-button>
            <div style="color: #8d8d8d; font-size: small; margin-left: 10px;">
              最多能添加 {{ maxNum }} 张图片，点击图片可以删除。
            </div>
          </div>
          <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              multiple
              @change="handleFileChange"
              style="display: none"
          />
          <div class="image-preview" v-if="imageUrls.length > 0">
            <img
                v-for="(url, index) in imageUrls"
                :key="index"
                :src="url"
                alt="预览图片"
                style="max-width: 260px; max-height: 200px; margin: 5px"
                @click="removeImage(index)"
            />
          </div>
        </div>

      </el-form>
      <!--底部 -->
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="save">保存</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <!--赛事场地信息展示-->
  <div class="card" style="min-height: calc(100vh - 80px)">
    <el-table :data="venues" stripe>
      <el-table-column label="序号" type="index"></el-table-column>
      <el-table-column label="ID" prop="id"></el-table-column>
      <el-table-column label="名称" prop="name"></el-table-column>
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrls && row.imageUrls.split(',')[0]"
            :src="'data:image/jpeg;base64,' + row.imageUrls.split(',')[0]"
            :preview-src-list="row.imageUrls.split(',').map(url => 'data:image/jpeg;base64,' + url)"
            :initial-index="0"
            fit="contain"
            style="width: 80px; height: 80px; border-radius: 4px; cursor: pointer;"
            :preview-teleported="true"
          />
          <span v-else>暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="场地类型" prop="type"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="table-operations">
            <el-button type="primary" size="small" @click="editVenue(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-popconfirm
              title="确定要删除这个场地吗？"
              @confirm="deleteVenue(row.id)"
            >
              <template #reference>
                <el-button type="danger" size="small">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import {Edit, Search, Delete} from "@element-plus/icons-vue";
import { reactive, ref, onMounted } from 'vue'
import {ElButton, ElDatePicker, ElForm, ElImage, ElMessage, ElTable, ElTableColumn, ElPopconfirm} from 'element-plus';
import axios from 'axios';

const dialogFormVisible = ref(false)
const formLabelWidth = ref('120px');

const form = reactive({
  name: '',
  province: '', // 省级编码
  city: '',     // 市级编码
  district: '',  // 区级编码
  address: '',
  type: '',
  price: '',
  peopleNum: '',
  commend: '',
  facilities:[],
  imageUrls: [],
  date:'',
  teams:'',
  id:'',
})

const provinces = ref([]);
const cities = ref([]);
const districts = ref([]);
const refForm = ref();
const validatePeopleNumber = (rule, value, callback) => {
  if (/^\d+$/.test(value)) {
    callback();
  } else {
    callback(new Error('只能输入数字'));
  }
};
const validatePrice = (rule, value, callback) => {
  // 正则表达式，匹配整数或者最多两位小数的数字
  if (/^\d+(\.\d{1,2})?$/.test(value)) {
    callback();
  } else {
    callback(new Error('只能输入精度为 2 的数字'));
  }
};
const rules = {
  peopleNum: [
    { validator: validatePeopleNumber, trigger: ['blur', 'change'] }
  ],
  price: [
    { validator: validatePrice, trigger: ['blur', 'change'] }
  ],
};
const fileInputRef = ref<HTMLInputElement | null>(null);
const imageUrls = ref<string[]>([]);
const maxNum = 4;
const save = () => {
  dialogFormVisible.value = false;
  // 处理图片，去掉base64头部
  form.imageUrls = imageUrls.value.map(url => {
    // 如果包含base64头部，则去掉
    if (url.includes('base64,')) {
      return url.split('base64,')[1];
    }
    return url;
  });
  refForm.value.validate((valid) => {
    if (valid) {
      // 组装包含id的数据（编辑时需要）
      const formData = {
        id: form.id, // 必须包含id，用于后端识别更新
        name: form.name,
        province: form.province, // 直接传递编码（非名称，名称由后端根据编码查询）
        city: form.city,
        district: form.district,
        address: form.address,
        type: form.type,
        price: parseFloat(form.price),
        peopleNum: parseInt(form.peopleNum),
        commend: form.commend,
        facilities: form.facilities.join(','), // 数组转字符串（后端存储格式）
        imageUrls: form.imageUrls.join(','),
        date: form.date, // 日期会自动序列化为ISO字符串
        teams: form.teams
      };

      // 根据是否有id判断请求类型和接口
      const request = form.id ? axios.put : axios.post;
      const url = form.id
          ? `/api/admin/UpdateVenue/${form.id}` // 编辑接口（PUT请求，假设接口为/updateVenue）
          : `/api/admin/AddVenue`; // 新增接口（POST请求）

      request(url, formData, {
        headers: { "Content-Type": "application/json" }
      })
          .then((response) => {
            // 提示信息区分新增和编辑
            ElMessage.success(form.id ? "更新场地成功！" : "新增场地成功！");
            fetchVenues(); // 刷新表格数据
          })
          .catch((error) => {
            ElMessage.error(form.id ? "更新失败，请重试！" : "保存失败，请检查输入！");
            console.error(error);
          });
    }
  });
};

const cancel = () => {
  dialogFormVisible.value = false;
  window.location.reload();
};
const openFileInput = () => {
  if (fileInputRef.value) {
    fileInputRef.value.click();
  }
};
const handleFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement;
  const files = input.files;
  if (files) {
    const remainsNum = maxNum - imageUrls.value.length;
    if (remainsNum <= 0) {
      ElMessage.warning('最多只能添加4张图片。');
      return;
    }
    const validFiles = Array.from(files).slice(0, remainsNum);
    for (let i = 0; i < validFiles.length; i++) {
      const file = validFiles[i];
      const reader = new FileReader();
      reader.onload = (e) => {
        if (e.target) {
          imageUrls.value.push(e.target.result as string);
        }
      };
      reader.readAsDataURL(file);
    }
    if (files.length > remainsNum) {
      ElMessage.warning('由于最多只能添加4张图片，部分图片未被添加。');
    }
  }
};

const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1);
};

// 获取所有省份
const getProvinces = async () => {
  try {
    const response = await axios.get('/api/areas/provinces');
    provinces.value = response.data;

  } catch (error) {
    console.error('获取省份数据失败:', error);
    ElMessage.error('获取省份数据失败，请稍后重试');
  }
};

// 根据省份编码加载城市
const loadCitiesByProvince = async () => {
  if (!form.province) {
    cities.value = [];
    districts.value = [];
    form.city = '';
    form.district = '';
    return;
  }
  try {
    const response = await axios.get(`/api/areas/cities/${form.province}`);
    cities.value = response.data;
    districts.value = [];
    form.city = '';
    form.district = '';
  } catch (error) {
    console.error('获取城市数据失败:', error);
  }
};

// 根据城市编码加载区县
const loadDistrictsByCity = async () => {
  if (!form.city) {
    districts.value = [];
    form.district = '';
    return;
  }
  try {
    const response = await axios.get(`/api/areas/districts/${form.city}`);
    districts.value = response.data;
    form.district = '';
  } catch (error) {
    console.error('获取区县数据失败:', error);
  }
};

// 组件挂载时获取所有省份
onMounted(() => {
  // 检查组件的 DOM 元素是否已经插入到页面中
  const appElement = document.getElementById('app');
  if (appElement) {
    console.log('组件已挂载到页面');
  }
  getProvinces();
});


const venues = ref([]);
const total = ref(0);  // 添加 total 变量定义

const fetchVenues = async () => {
  try {
    const response = await axios.get('/api/admin/GetVenues');
    venues.value = response.data.data;

  } catch (error) {

  }
};


onMounted(() => {
  fetchVenues();
});



const editVenue = (row) => {
  dialogFormVisible.value = true;
  // 直接使用row中的字段（假设province/city/district是编码）
  form.name = row.name;
  form.type = row.type;
  form.province = row.province; // 省份编码（如110000）
  form.city = row.city; // 城市编码（如110100）
  form.district = row.district; // 区县编码（如110101）
  form.address = row.address;
  form.price = row.price.toString(); // 输入框需要字符串
  form.peopleNum = row.peopleNum.toString(); // 输入框需要字符串
  form.commend = row.commend;
  // 处理多选框：将数据库中的字符串拆分为数组（假设存储为"篮球架,照明设备"）
  form.facilities = row.facilities.split(',');
  // 处理图片：将数据库中的字符串拆分为数组（多个URL用逗号分隔）
  form.imageUrls = row.imageUrls.split(',');
  // 处理日期：假设后端返回ISO字符串，直接赋值给el-date-picker
  form.date = row.date;
  form.teams = row.teams;
  form.id = row.id.toString(); // 确保获取的 id 为字符串类型

  // 手动触发城市和区县的加载（避免下拉框无数据）
  loadCitiesByProvince(); // 根据form.province加载城市
  // 延迟加载区县（确保城市数据已加载）
  setTimeout(() => {
    if (form.city) { // 城市编码存在时加载区县
      loadDistrictsByCity();
    }
  }, 100);
};



const deleteVenue = async (venueId) => {
  try {
    await axios.delete(`/api/admin/DeleteVenue/${venueId}`, {
      headers: {
        'Content-Type': 'application/json'
      }
    });
    ElMessage.success("删除成功！");
    fetchVenues(); // 重新获取场地列表
  } catch (error) {
    ElMessage.error("删除失败，请检查网络或重试");
  }
};

const searchQuery = ref(''); // 添加这一行
const searching = ref(false);

const searchVenues = async () => {
  const query = searchQuery.value;
  searching.value = true;
  try {
    const response = await axios.get(`/api/admin/SearchVenues?name=${query}`, {
      headers: {
        'Content-Type': 'application/json'
      }
    });
    venues.value = response.data.data;
    total.value = response.data.total || response.data.data.length;
  } catch (error) {
    ElMessage.error("搜索失败，请检查网络或输入内容");
  } finally {
    searching.value = false;
  }
};

// 添加组件名称
defineOptions({
  name: 'AdminEventVenueManagement'
})

</script>

<style scoped>
.image-preview {
  display: flex;
  flex-wrap: wrap;
  margin-top: 15px;
}
.el-checkbox {
  min-width: 100px;
  margin-left: 30px;
  margin-bottom: 5px;
}

/* 调整选择框间距 */
.el-form-item__content {
  display: flex;
  gap: 10px;
}

/* 添加图片预览相关样式 */
:deep(.el-image-viewer__wrapper) {
  background-color: rgba(0, 0, 0, 0.9);
}

:deep(.el-image-viewer__img) {
  max-width: 90vw;
  max-height: 90vh;
  object-fit: contain;
}

:deep(.el-image-viewer__actions) {
  background-color: rgba(0, 0, 0, 0.5);
}

:deep(.el-image-viewer__canvas) {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>