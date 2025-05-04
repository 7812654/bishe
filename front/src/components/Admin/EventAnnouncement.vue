<template>
  <div>
    <h2>赛事公告</h2>
    <el-button @click="addAnnouncementVisible = true">添加公告</el-button>
    <el-table :data="announcements" stripe>
      <el-table-column label="ID" prop="id"></el-table-column>
      <el-table-column label="标题" prop="title"></el-table-column>
      <el-table-column label="内容" prop="content"></el-table-column>
      <el-table-column label="发布时间" prop="publishTime"></el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button @click="editAnnouncement(row)">编辑</el-button>
          <el-button @click="deleteAnnouncement(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="addAnnouncementVisible" title="添加公告">
      <el-form :model="newAnnouncement" :rules="rules" ref="addFormRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newAnnouncement.title" autocomplete="off" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" v-model="newAnnouncement.content" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addAnnouncementVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAnnouncement">保存</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog v-model="editAnnouncementVisible" title="编辑公告">
      <el-form :model="editAnnouncementData" :rules="rules" ref="editFormRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editAnnouncementData.title" autocomplete="off" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" v-model="editAnnouncementData.content" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editAnnouncementVisible = false">取消</el-button>
          <el-button type="primary" @click="updateAnnouncement">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, toRefs } from 'vue';
import { ElMessage, ElForm } from 'element-plus';

const announcements = ref([
  { id: 1, title: '赛事公告1', content: '这是赛事公告1的内容', publishTime: '2024-10-01' },
  { id: 2, title: '赛事公告2', content: '这是赛事公告2的内容', publishTime: '2024-10-02' }
]);

const addAnnouncementVisible = ref(false);
const newAnnouncement = reactive({
  title: '',
  content: ''
});

const editAnnouncementVisible = ref(false);
const editAnnouncementData = reactive({
  id: null,
  title: '',
  content: ''
});

const addFormRef = ref(null);
const editFormRef = ref(null);

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ]
};

const saveAnnouncement = () => {
  addFormRef.value.validate((valid) => {
    if (valid) {
      const newId = announcements.value.length > 0 ? announcements.value[announcements.value.length - 1].id + 1 : 1;
      const newItem = {
        id: newId,
        ...newAnnouncement,
        publishTime: new Date().toLocaleDateString()
      };
      announcements.value.push(newItem);
      addAnnouncementVisible.value = false;
      newAnnouncement.title = '';
      newAnnouncement.content = '';
      ElMessage.success('公告添加成功');
    }
  });
};

const editAnnouncement = (row) => {
  editAnnouncementData.id = row.id;
  editAnnouncementData.title = row.title;
  editAnnouncementData.content = row.content;
  editAnnouncementVisible.value = true;
};

const updateAnnouncement = () => {
  editFormRef.value.validate((valid) => {
    if (valid) {
      const index = announcements.value.findIndex(item => item.id === editAnnouncementData.id);
      if (index !== -1) {
        announcements.value[index] = {
          ...announcements.value[index],
          ...editAnnouncementData
        };
        editAnnouncementVisible.value = false;
        ElMessage.success('公告更新成功');
      }
    }
  });
};

const deleteAnnouncement = (id) => {
  const index = announcements.value.findIndex(item => item.id === id);
  if (index !== -1) {
    announcements.value.splice(index, 1);
    ElMessage.success('公告删除成功');
  }
};
</script>

<style scoped>
</style>