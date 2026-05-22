<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="需求名称">
          <el-input v-model="queryParams.name" placeholder="请输入" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="归属系统">
          <el-input v-model="queryParams.systemName" placeholder="请输入" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="请选择" style="width: 100px">
            <el-option label="待填写" value="PENDING" />
            <el-option label="已填写" value="FILLED" />
            <el-option label="已核定" value="APPROVED" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索名称/描述" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="table-card">
      <div class="btn-group">
        <el-button v-if="showAdminOps" type="primary" size="small" icon="el-icon-plus" @click="handleAdd">新增</el-button>
        <el-button v-if="showAdminOps" type="danger" size="small" icon="el-icon-delete" :disabled="selectedIds.length === 0"
          @click="handleBatchDelete">批量删除</el-button>
        <el-upload v-if="showAdminOps" class="upload-btn" action="/api/requirement/import" accept=".xlsx,.xls"
          :show-file-list="false" :on-success="handleImportSuccess" :on-error="handleImportError"
          :before-upload="beforeUpload">
          <el-button type="warning" size="small" icon="el-icon-upload2">导入需求</el-button>
        </el-upload>
        <el-link v-if="showAdminOps" type="primary" :underline="false" href="/api/requirement/template" target="_blank"
          style="margin-left: 10px;">
          <i class="el-icon-document"></i> 下载导入模板
        </el-link>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe size="mini" v-loading="loading"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="45" v-if="showAdminOps" />
        <el-table-column prop="name" label="需求名称" min-width="150">
          <template slot-scope="scope">
            <el-link type="primary" @click="handleViewDetail(scope.row)">{{ scope.row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="需求描述" min-width="200">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.description || ''" placement="top" :disabled="!scope.row.description">
              <span class="ellipsis-text">{{ scope.row.description || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="productManagerName" label="产品经理" width="100" />
        <el-table-column prop="systemName" label="归属系统" width="100" />
        <el-table-column prop="initialWorkload" label="初核工作量" width="100" align="right">
          <template slot-scope="scope">{{ scope.row.initialWorkload != null ? scope.row.initialWorkload + ' 人天' :
            '-' }}</template>
        </el-table-column>
        <el-table-column prop="initialAmount" label="初核金额" width="100" align="right">
          <template slot-scope="scope">{{ scope.row.initialAmount != null ? scope.row.initialAmount + ' 元' :
            '-' }}</template>
        </el-table-column>
        <el-table-column prop="finalWorkload" label="最终核定" width="90" align="right">
          <template slot-scope="scope">{{ scope.row.finalWorkload != null ? scope.row.finalWorkload + ' 人天' : '-'
            }}</template>
        </el-table-column>
        <el-table-column prop="reducedWorkload" label="核减" width="80" align="right">
          <template slot-scope="scope">{{ scope.row.reducedWorkload != null ? scope.row.reducedWorkload + ' 人天' :
            '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <!-- 产品经理操作：填写工作量 + 提交审核 -->
            <el-button v-if="userRole === 'PRODUCT_MANAGER' && scope.row.status === 'PENDING'" type="text" size="small"
              @click="handleFillWorkload(scope.row)">填写工作量</el-button>
            <el-button v-if="userRole === 'PRODUCT_MANAGER' && scope.row.status === 'PENDING' && scope.row.finalWorkload != null"
              type="text" size="small" style="color: #67c23a" @click="handleSubmitReview(scope.row)">提交审核</el-button>
            <!-- 开发管理员操作：催办 + 核定 -->
            <el-button v-if="userRole === 'DEVELOP_ADMIN' && scope.row.status === 'PENDING'" type="text" size="small"
              style="color: #e6a23c" @click="handleUrge(scope.row)">催办</el-button>
            <el-button v-if="userRole === 'DEVELOP_ADMIN' && scope.row.status === 'FILLED'" type="text" size="small"
              style="color: #409eff" @click="handleApprove(scope.row)">核定</el-button>
            <!-- 系统管理员操作 -->
            <el-button v-if="userRole === 'SYSTEM_ADMIN'" type="text" size="small"
              @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="userRole === 'SYSTEM_ADMIN'" type="text" size="small" style="color: #f56c6c"
              @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination background layout="total, sizes, prev, pager, next, jumper" :total="total"
        :page-size="queryParams.size" :current-page="queryParams.current" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" style="margin-top: 15px; text-align: right" />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="120px" size="small">
        <el-form-item label="需求名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入需求名称" />
        </el-form-item>
        <el-form-item label="需求描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入需求描述" />
        </el-form-item>
        <el-form-item label="产品经理姓名" prop="productManagerName">
          <el-input v-model="form.productManagerName" placeholder="请输入产品经理姓名" />
        </el-form-item>
        <el-form-item label="归属系统">
          <el-input v-model="form.systemName" placeholder="请输入归属系统" />
        </el-form-item>
        <el-form-item label="初核工作量（人天）">
          <el-input-number v-model="form.initialWorkload" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="初核金额（元）">
          <el-input-number v-model="form.initialAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>

    <!-- 填写工作量弹窗 -->
    <el-dialog title="填写最终核定工作量" :visible.sync="workloadVisible" width="500px">
      <div v-if="currentRow">
        <el-descriptions :column="1" border size="small" style="margin-bottom: 20px">
          <el-descriptions-item label="需求名称">{{ currentRow.name }}</el-descriptions-item>
          <el-descriptions-item label="初核工作量">{{ currentRow.initialWorkload != null ? currentRow.initialWorkload + ' 人天' :
            '-' }}</el-descriptions-item>
          <el-descriptions-item label="初核金额">{{ currentRow.initialAmount != null ? currentRow.initialAmount + ' 元' : '-'
            }}</el-descriptions-item>
        </el-descriptions>
        <el-form :model="workloadForm" label-width="150px" size="small">
          <el-form-item label="最终核定工作量（人天）" required>
            <el-input-number v-model="workloadForm.finalWorkload" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-form>
      </div>
      <span slot="footer">
        <el-button @click="workloadVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitWorkload">保存并提交</el-button>
      </span>
    </el-dialog>

    <!-- 催办弹窗 -->
    <el-dialog title="催办" :visible.sync="urgeVisible" width="500px">
      <div v-if="currentRow">
        <el-descriptions :column="1" border size="small" style="margin-bottom: 20px">
          <el-descriptions-item label="需求名称">{{ currentRow.name }}</el-descriptions-item>
          <el-descriptions-item label="产品经理">{{ currentRow.productManagerName }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentRow.status)" size="small">{{ currentRow.status }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-form label-width="80px" size="small">
          <el-form-item label="催办内容" required>
            <el-input v-model="urgeContent" type="textarea" :rows="3" placeholder="请输入催办内容" />
          </el-form-item>
        </el-form>
        <el-divider>历史催办记录</el-divider>
        <div v-if="urgeRecords.length === 0" style="text-align: center; color: #909399; padding: 10px">
          暂无催办记录
        </div>
        <el-timeline v-else>
          <el-timeline-item v-for="item in urgeRecords" :key="item.id" :timestamp="item.createTime" placement="top">
            <p><strong>{{ item.operatorName }}</strong>：{{ item.content }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
      <span slot="footer">
        <el-button @click="urgeVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitUrge" :loading="urgeLoading">确定催办</el-button>
      </span>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog title="需求详情" :visible.sync="detailVisible" width="700px">
      <div v-if="detailData">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="需求名称" :span="2">{{ detailData.name }}</el-descriptions-item>
          <el-descriptions-item label="需求描述" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品经理">{{ detailData.productManagerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="归属系统">{{ detailData.systemName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="初核工作量">{{ detailData.initialWorkload != null ? detailData.initialWorkload + ' 人天'
            : '-' }}</el-descriptions-item>
          <el-descriptions-item label="初核金额">{{ detailData.initialAmount != null ? detailData.initialAmount + ' 元' : '-'
            }}</el-descriptions-item>
          <el-descriptions-item label="最终核定工作量">{{ detailData.finalWorkload != null ? detailData.finalWorkload + ' 人天'
            : '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="核减工作量">{{ detailData.reducedWorkload != null ? detailData.reducedWorkload + ' 人天'
            : '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailData.status)" size="small">{{ detailData.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <span slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getRequirementList,
  addRequirement,
  updateRequirement,
  deleteRequirement,
  batchDeleteRequirements,
  fillFinalWorkload,
  submitReview,
  approveRequirement
} from '@/api/requirement'
import { urgeRequirement, getUrgeList } from '@/api/urge'

export default {
  name: 'Requirement',
  data() {
    return {
      userRole: '',
      userId: '',
      showAdminOps: false,
      loading: false,
      selectedIds: [],
      queryParams: {
        name: '',
        systemName: '',
        status: '',
        keyword: '',
        current: 1,
        size: 10
      },
      tableData: [],
      total: 0,
      // 新增/编辑弹窗
      dialogVisible: false,
      dialogTitle: '',
      form: {
        id: null,
        name: '',
        description: '',
        productManagerName: '',
        systemName: '',
        initialWorkload: null,
        initialAmount: null
      },
      formRules: {
        name: [{ required: true, message: '请输入需求名称', trigger: 'blur' }]
      },
      // 填写工作量弹窗
      workloadVisible: false,
      workloadForm: {
        finalWorkload: null
      },
      // 催办弹窗
      urgeVisible: false,
      urgeContent: '',
      urgeRecords: [],
      urgeLoading: false,
      // 详情弹窗
      detailVisible: false,
      detailData: null,
      // 当前操作的行
      currentRow: null
    }
  },
  created() {
    const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
    this.userRole = userInfo.role || ''
    this.userId = userInfo.id || ''
    this.showAdminOps = this.userRole === 'DEVELOP_ADMIN' || this.userRole === 'SYSTEM_ADMIN'
    this.loadData()
  },
  methods: {
    getStatusType(status) {
      const map = {
        'PENDING': 'info',
        'FILLED': 'warning',
        'APPROVED': 'success'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'PENDING': '待填写',
        'FILLED': '已填写',
        'APPROVED': '已核定'
      }
      return map[status] || status
    },
    loadData() {
      this.loading = true
      getRequirementList(this.queryParams).then(res => {
        this.tableData = res.data.records
        this.total = res.data.total
      }).finally(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.queryParams.current = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = {
        name: '',
        systemName: '',
        status: '',
        keyword: '',
        current: 1,
        size: 10
      }
      this.loadData()
    },
    handleSizeChange(val) {
      this.queryParams.size = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.queryParams.current = val
      this.loadData()
    },
    handleSelectionChange(selection) {
      this.selectedIds = selection.map(item => item.id)
    },
    // 新增
    handleAdd() {
      this.dialogTitle = '新增需求'
      this.form = {
        id: null,
        name: '',
        description: '',
        productManagerName: '',
        systemName: '',
        initialWorkload: null,
        initialAmount: null
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate()
        }
      })
    },
    // 编辑
    handleEdit(row) {
      this.dialogTitle = '编辑需求'
      this.form = {
        id: row.id,
        name: row.name,
        description: row.description,
        productManagerName: row.productManagerName,
        systemName: row.systemName,
        initialWorkload: row.initialWorkload,
        initialAmount: row.initialAmount
      }
      this.dialogVisible = true
    },
    // 提交新增/编辑
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const api = this.form.id ? updateRequirement : addRequirement
          api(this.form).then(res => {
            if (res.code === 200) {
              this.$message.success('操作成功')
              this.dialogVisible = false
              this.loadData()
            }
          })
        }
      })
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除该需求吗？', '提示', { type: 'warning' }).then(() => {
        deleteRequirement(row.id).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          }
        })
      })
    },
    // 批量删除
    handleBatchDelete() {
      if (this.selectedIds.length === 0) {
        this.$message.warning('请先选择要删除的数据')
        return
      }
      this.$confirm(`确定要删除选中的 ${this.selectedIds.length} 条数据吗？`, '提示', { type: 'warning' }).then(() => {
        batchDeleteRequirements(this.selectedIds).then(res => {
          if (res.code === 200) {
            this.$message.success('批量删除成功')
            this.selectedIds = []
            this.loadData()
          }
        })
      })
    },
    // 查看详情
    handleViewDetail(row) {
      this.detailVisible = true
      this.detailData = row
    },
    // 填写工作量
    handleFillWorkload(row) {
      this.currentRow = row
      this.workloadForm.finalWorkload = row.finalWorkload || null
      this.workloadVisible = true
    },
    // 提交工作量
    handleSubmitWorkload() {
      if (this.workloadForm.finalWorkload === null || this.workloadForm.finalWorkload < 0) {
        this.$message.warning('请输入有效的最终核定工作量')
        return
      }
      fillFinalWorkload(this.currentRow.id, this.workloadForm.finalWorkload).then(res => {
        if (res.code === 200) {
          this.$message.success('填写成功')
          this.workloadVisible = false
          this.loadData()
        }
      })
    },
    // 提交审核
    handleSubmitReview(row) {
      this.$confirm('确定要提交审核吗？提交后状态将变为"已填写"。', '提示', { type: 'warning' }).then(() => {
        submitReview(row.id).then(res => {
          if (res.code === 200) {
            this.$message.success('提交审核成功')
            this.loadData()
          }
        })
      })
    },
    // 核定
    handleApprove(row) {
      this.$confirm('确定要核定该需求吗？核定后状态将变为"已核定"。', '提示', { type: 'warning' }).then(() => {
        approveRequirement(row.id).then(res => {
          if (res.code === 200) {
            this.$message.success('核定成功')
            this.loadData()
          }
        })
      })
    },
    // 催办
    async handleUrge(row) {
      this.currentRow = row
      this.urgeContent = ''
      this.urgeVisible = true
      // 加载历史催办记录
      try {
        const res = await getUrgeList(row.id)
        if (res.code === 200) {
          this.urgeRecords = res.data.records || []
        }
      } catch (e) {
        this.urgeRecords = []
      }
    },
    handleSubmitUrge() {
      if (!this.urgeContent.trim()) {
        this.$message.warning('请输入催办内容')
        return
      }
      this.urgeLoading = true
      urgeRequirement(this.currentRow.id, this.urgeContent).then(res => {
        if (res.code === 200) {
          this.$message.success('催办成功')
          this.urgeVisible = false
        }
      }).finally(() => {
        this.urgeLoading = false
      })
    },
    // 导入导出
    beforeUpload(file) {
      const isExcel = file.name.endsWith('.xlsx') || file.name.endsWith('.xls')
      if (!isExcel) {
        this.$message.error('只能上传Excel文件')
        return false
      }
      return true
    },
    handleImportSuccess(res) {
      if (res.code === 200) {
        this.$message.success(res.data.message || '导入成功')
        this.loadData()
      } else {
        this.$message.warning(res.message || '导入失败')
      }
    },
    handleImportError(err) {
      this.$message.error('导入失败，请检查文件格式')
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 0;
}

.search-card {
  margin-bottom: 8px;
}

.search-card .el-form-item {
  margin-bottom: 0;
}

.table-card {
  background: #fff;
}

.btn-group {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
}

.upload-btn {
  display: inline-block;
  margin-left: 10px;
}

.ellipsis-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
