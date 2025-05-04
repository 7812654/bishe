<template>
  <div class="card" style="padding: 10px">
    <el-input
        style="width: 200px; margin-right: 5px"
        placeholder="请输入赛事名称或场地名称查询"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
    </el-input>
    <el-button type="primary">查 询</el-button>
  </div>
  <!-- 添加赛事 -->
  <div class="card" style="padding: 3px">
    <el-button
        @click="dialogFormVisible = true"
        type="primary"
    >
      <el-icon><Edit /></el-icon>添加赛事
    </el-button>
    <el-dialog
        v-model="dialogFormVisible"
        title="添加赛事信息"
        width="650"
    >
      <el-form
          :model="form"
          :rules="rules"
          ref="refForm"
      >
        <!-- 赛事名称 -->
        <el-form-item
            label="赛事名称："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <el-input v-model="form.name" autocomplete="off" />
        </el-form-item>
        <!-- 赛事类型 -->
        <el-form-item
            label="赛事类型："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <el-select v-model="form.type" placeholder="请选择赛事类型">
            <el-option label="常规赛" value="常规赛" />
            <el-option label="季后赛" value="季后赛" />
            <el-option label="友谊赛" value="友谊赛" />
          </el-select>
        </el-form-item>
        <!-- 地理位置 -->
        <el-form-item
            label="地理位置："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <!-- 省级选择 -->
          <el-select
              v-model="form.province"
              placeholder="请选择省份"
              style="width: 240px; margin-right: 10px;"
              @change="loadCitiesByProvince"
          >
            <el-option value="" label="请选择省份" />
            <el-option
                v-for="province in provinces"
                :key="province.code"
                :label="province.name"
                :value="province.code"
            />
          </el-select>
          <!-- 市级选择 -->
          <el-select
              v-model="form.city"
              placeholder="请选择城市"
              style="width: 240px; margin-right: 10px;"
              @change="loadVenuesByCity"
          >
            <el-option value="" label="请选择城市" />
            <el-option
                v-for="city in cities"
                :key="city.code"
                :label="city.name"
                :value="city.code"
            />
          </el-select>
          <!-- 场地选择 -->
          <el-select
              v-model="form.venue"
              placeholder="请选择场地"
              style="width: 240px"
          >
            <el-option value="" label="请选择场地" />
            <el-option
                v-for="venue in venues"
                :key="venue.id"
                :label="venue.name"
                :value="venue.id"
            />
          </el-select>
        </el-form-item>
        <!-- 比赛时间 -->
        <el-form-item
            label="比赛时间："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <el-date-picker
              v-model="form.date"
              type="datetime"
              placeholder="选择比赛时间"
          />
        </el-form-item>
        <!-- 参赛队伍 -->
        <el-form-item
            label="参赛队伍："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <el-input v-model="form.teams" autocomplete="off" placeholder="多个队伍用逗号分隔" />
        </el-form-item>
        <!-- 赛事介绍 -->
        <el-form-item
            label="赛事介绍："
            :label-width="formLabelWidth"
            style="font-weight: bold;"
        >
          <el-input v-model="form.introduction" autocomplete="off" />
        </el-form-item>
        <!-- 添加图片 -->
        <div class="divStyle" style="width: 550px; margin-left: 35px; height: 430px;">
          <div style="display: flex; align-items: center;">
            <el-button @click="openFileInput">添加赛事照片</el-button>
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
      <!-- 对话框底部 -->
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="save">保存</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <!-- 赛事信息展示 -->
  <div class="card" style="min-height: calc(100vh - 80px)">
    <el-table
        :data="eventList"
        stripe
    >
      <el-table-column label="序号" type="index" />
      <el-table-column label="赛事ID" prop="id" />
      <el-table-column label="赛事名称" prop="name" />
      <el-table-column label="赛事图片">
        <template #default="{ row }">
          <el-image
              v-for="(image, index) in row.imageUrls"
              :key="index"
              :src="image"
              style="width: 50px; height: 50px; margin: 5px"
          />
        </template>
      </el-table-column>
      <el-table-column label="赛事类型" prop="type" />
      <el-table-column label="比赛时间" prop="date" />
      <el-table-column label="参赛队伍" prop="teams" />
      <el-table-column label="举办场地" prop="venueName" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button @click="editEvent(row)">编辑</el-button>
          <el-button @click="deleteEvent(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script lang="ts" setup>
import { Edit, Search } from "@element-plus/icons-vue";
import { reactive, ref, onMounted } from "vue";
import {
  ElForm,
  ElMessage,
  ElTable,
  ElTableColumn,
  ElImage,
  ElButton,
  ElSelect,
  ElOption,
  ElDatePicker,
  type FormInstance
} from "element-plus";
import axios from "axios";

// 定义地区数据结构
interface Area {
  code: string;
  name: string;
}

// 定义场地数据结构
interface Venue {
  id: number;
  name: string;
  province: string;
  city: string;
}

// 定义赛事数据结构
interface Event {
  id: number;
  name: string;
  type: string;
  province: string;
  city: string;
  venue: number;
  venueName: string;
  date: string;
  teams: string;
  introduction: string;
  imageUrls: string[];
}

// 响应式变量
const dialogFormVisible = ref(false);
const formLabelWidth = ref("120px");
const form = reactive<Event>({
  id: 0,
  name: "",
  type: "",
  province: "",
  city: "",
  venue: 0,
  venueName: "",
  date: "",
  teams: "",
  introduction: "",
  imageUrls: []
});
const provinces = ref<Area[]>([]);
const cities = ref<Area[]>([]);
const venues = ref<Venue[]>([]);
const refForm = ref<FormInstance>();
const fileInputRef = ref<HTMLInputElement | null>(null);
const imageUrls = ref<string[]>([]);
const maxNum = 4;
const eventList = ref<Event[]>([]);

// 表单验证规则
const validateDate = (rule: any, value: any, callback: any) => {
  if (value) {
    callback();
  } else {
    callback(new Error("请选择比赛时间"));
  }
};

const rules = {
  date: [
    { validator: validateDate, trigger: ["blur", "change"] }
  ]
};

// 保存表单数据
const save = () => {
  dialogFormVisible.value = false;
  refForm.value?.validate((valid) => {
    if (valid) {
      const formData: Event = {
        ...form,
        imageUrls: imageUrls.value
      };

      if (form.id) {
        // 更新赛事信息
        updateEvent(formData);
      } else {
        // 添加新赛事信息
        addEvent(formData);
      }

      // 清空表单
      resetForm();
    }
  });
};

// 取消表单操作
const cancel = () => {
  dialogFormVisible.value = false;
  resetForm();
};

// 打开文件选择器
const openFileInput = () => {
  fileInputRef.value?.click();
};

// 处理文件选择
// 修改参数名以避免冲突
const handleFileChange = (e: Event) => {
  const input = e.target as HTMLInputElement;
  const files = input.files;
  if (files) {
    const remainsNum = maxNum - imageUrls.value.length;
    if (remainsNum <= 0) {
      ElMessage.warning("最多只能添加4张图片。");
      return;
    }
    const validFiles = Array.from(files).slice(0, remainsNum);
    validFiles.forEach((file) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        if (e.target) {
          imageUrls.value.push(e.target.result as string);
        }
      };
      reader.readAsDataURL(file);
    });
    if (files.length > remainsNum) {
      ElMessage.warning("由于最多只能添加4张图片，部分图片未被添加。");
    }
  }
};

// 删除图片
const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1);
};

// 获取所有省份
const getProvinces = async () => {
  try {
    const response = await axios.get<Area[]>("/api/areas/provinces");
    provinces.value = response.data;
  } catch (error) {
    console.error("获取省份数据失败:", error);
    ElMessage.error("获取省份数据失败，请稍后重试");
  }
};

// 根据省份编码加载城市
const loadCitiesByProvince = async () => {
  if (!form.province) {
    cities.value = [];
    venues.value = [];
    form.city = "";
    form.venue = 0;
    return;
  }
  try {
    const response = await axios.get<Area[]>(`/api/areas/cities/${form.province}`);
    cities.value = response.data;
    venues.value = [];
    form.city = "";
    form.venue = 0;
  } catch (error) {
    console.error("获取城市数据失败:", error);
  }
};

// 根据城市编码加载场地
const loadVenuesByCity = async () => {
  if (!form.city) {
    venues.value = [];
    form.venue = 0;
    return;
  }
  try {
    const response = await axios.get<Venue[]>(`/api/venues/${form.city}`);
    venues.value = response.data;
    form.venue = 0;
  } catch (error) {
    console.error("获取场地数据失败:", error);
  }
};

// 编辑赛事信息
const editEvent = (row: Event) => {
  dialogFormVisible.value = true;
  form.id = row.id;
  form.name = row.name;
  form.type = row.type;
  form.province = row.province;
  form.city = row.city;
  form.venue = row.venue;
  form.venueName = row.venueName;
  form.date = row.date;
  form.teams = row.teams;
  form.introduction = row.introduction;
  form.imageUrls = row.imageUrls;
  imageUrls.value = [...row.imageUrls];
};

// 删除赛事信息
const deleteEvent = (id: number) => {
  axios.delete(`/api/admin/DeleteEvent/${id}`)
      .then(() => {
        ElMessage.success("删除成功！");
        const index = eventList.value.findIndex((item) => item.id === id);
        if (index !== -1) {
          eventList.value.splice(index, 1);
        }
      })
      .catch((error) => {
        console.error("删除失败:", error);
        ElMessage.error("删除失败，请检查网络！");
      });
};

// 添加新赛事信息
const addEvent = (data: Event) => {
  axios.post<Event>("/api/admin/AddEvent", data)
      .then((response) => {
        ElMessage.success("保存成功！");
        eventList.value.push(response.data);
      })
      .catch((error) => {
        console.error("保存失败:", error);
        ElMessage.error("保存失败，请检查网络或输入内容！");
      });
};

// 更新赛事信息
const updateEvent = (data: Event) => {
  axios.put<Event>(`/api/admin/UpdateEvent/${data.id}`, data)
      .then((response) => {
        ElMessage.success("更新成功！");
        const index = eventList.value.findIndex((item) => item.id === data.id);
        if (index !== -1) {
          eventList.value[index] = response.data;
        }
      })
      .catch((error) => {
        console.error("更新失败:", error);
        ElMessage.error("更新失败，请检查网络或输入内容！");
      });
};

// 重置表单
const resetForm = () => {
  form.id = 0;
  form.name = "";
  form.type = "";
  form.province = "";
  form.city = "";
  form.venue = 0;
  form.venueName = "";
  form.date = "";
  form.teams = "";
  form.introduction = "";
  form.imageUrls = [];
  imageUrls.value = [];
};

// 组件挂载时获取所有省份和赛事列表
onMounted(() => {
  getProvinces();
  axios.get<Event[]>("/api/admin/GetEvents")
      .then((response) => {
        eventList.value = response.data;
      })
      .catch((error) => {
        console.error("获取赛事列表失败:", error);
        ElMessage.error("获取赛事列表失败，请稍后重试");
      });
});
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
</style>