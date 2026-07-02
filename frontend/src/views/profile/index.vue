<template>
  <div class="profile-page">
   <div class="profile-center">
    <!-- 左侧个人信息卡片 -->
    <aside class="profile-sidebar">
      <div class="user-card">
        <div class="user-avatar-section">
          <el-upload :show-file-list="false" :http-request="handleAvatarUpload" :before-upload="beforeAvatarUpload">
            <el-avatar :size="72" :src="userStore.avatar || DEFAULT_AVATAR">
              <el-icon :size="36"><UserFilled /></el-icon>
            </el-avatar>
          </el-upload>
          <div class="avatar-tip" @click.stop>更换头像</div>
        </div>
        <h3 class="user-name">{{ userStore.realName }}</h3>
        <el-tag size="small" effect="plain" type="primary">市民</el-tag>
        <div class="user-info-list">
          <div class="info-li"><span class="il">账号</span><span class="iv">{{ userStore.username }}</span></div>
          <div class="info-li"><span class="il">手机</span><span class="iv">{{ userStore.userInfo?.phone || '未绑定' }}</span></div>
          <div class="info-li"><span class="il">所属区</span><span class="iv">{{ userStore.userInfo?.districtName || '未设置' }}</span></div>
          <div class="info-li"><span class="il">注册时间</span><span class="iv">{{ formatDate(userStore.userInfo?.createdAt) }}</span></div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-actions">
        <div class="qa-title">快捷操作</div>
        <router-link to="/complaint/submit" class="qa-btn"><el-icon><Warning /></el-icon>投诉建议</router-link>
        <router-link to="/convenience" class="qa-btn"><el-icon><Search /></el-icon>便民服务</router-link>
        <router-link to="/portal" class="qa-btn"><el-icon><HomeFilled /></el-icon>办事大厅</router-link>
      </div>
    </aside>

    <!-- 右侧主内容区 -->
    <main class="profile-main">
      <!-- 顶部统计概览 -->
      <div class="stats-overview">
        <div class="stat-card stat-workorder" @click="activeTab='workorders'">
          <div class="stat-icon"><el-icon><Document /></el-icon></div>
          <div class="stat-meta">
            <div class="stat-num">{{ woTotal }}</div>
            <div class="stat-label">我的办件</div>
          </div>
        </div>
        <div class="stat-card stat-cert" @click="activeTab='certificates'">
          <div class="stat-icon"><el-icon><Medal /></el-icon></div>
          <div class="stat-meta">
            <div class="stat-num">{{ certificates.length }}</div>
            <div class="stat-label">我的证件</div>
          </div>
        </div>
        <div class="stat-card stat-complaint" @click="activeTab='complaints'">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-meta">
            <div class="stat-num">{{ cqTotal }}</div>
            <div class="stat-label">我的投诉</div>
          </div>
        </div>
        <div class="stat-card stat-favorite" @click="activeTab='favorites'">
          <div class="stat-icon"><el-icon><Star /></el-icon></div>
          <div class="stat-meta">
            <div class="stat-num">{{ favorites.length }}</div>
            <div class="stat-label">我的收藏</div>
          </div>
        </div>
        <div class="stat-card stat-notify" @click="activeTab='notifications'">
          <div class="stat-icon"><el-icon><Bell /></el-icon></div>
          <div class="stat-meta">
            <div class="stat-num">{{ unreadCount }}</div>
            <div class="stat-label">未读消息</div>
          </div>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- ===== 我的办件 ===== -->
        <el-tab-pane label="我的办件" name="workorders">
          <div class="tab-toolbar">
            <el-form :model="woQuery" inline>
              <el-form-item label="状态">
                <el-select v-model="woQuery.status" placeholder="全部" clearable style="width:130px" @change="loadWorkorders">
                  <el-option label="待受理" value="待受理" /><el-option label="受理中" value="受理中" />
                  <el-option label="审批中" value="审批中" /><el-option label="待办结" value="待办结" />
                  <el-option label="已办结" value="已办结" /><el-option label="已驳回" value="已驳回" />
                  <el-option label="已完成" value="已完成" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadWorkorders">查询</el-button>
              </el-form-item>
            </el-form>
          </div>
          <el-table :data="workorders" border stripe v-loading="woLoading" empty-text="暂无办件记录">
            <el-table-column prop="orderNo" label="申请编号" width="160" />
            <el-table-column prop="title" label="事项名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="deptName" label="受理部门" width="140" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="申请时间" width="160" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="goWorkorderDetail(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="tab-pagination" v-if="woTotal > woQuery.size">
            <el-pagination v-model:current-page="woQuery.page" :total="woTotal" :page-size="woQuery.size" layout="total,prev,pager,next" @current-change="loadWorkorders" small />
          </div>
        </el-tab-pane>

        <!-- ===== 我的投诉 ===== -->
        <el-tab-pane label="我的投诉" name="complaints">
          <div class="tab-toolbar">
            <el-form :model="cqQuery" inline>
              <el-form-item label="状态">
                <el-select v-model="cqQuery.status" placeholder="全部" clearable style="width:130px" @change="loadComplaints">
                  <el-option label="待受理" value="待受理" /><el-option label="受理中" value="受理中" />
                  <el-option label="已办结" value="已办结" /><el-option label="已驳回" value="已驳回" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadComplaints">查询</el-button>
              </el-form-item>
            </el-form>
          </div>
          <el-table :data="complaints" border stripe v-loading="cqLoading" empty-text="暂无投诉记录">
            <el-table-column prop="complaintNo" label="编号" width="160" />
            <el-table-column label="类型" width="80">
              <template #default="{ row }">{{ complaintTypeLabel(row.type) }}</template>
            </el-table-column>
            <el-table-column prop="content" label="投诉内容" min-width="180" show-overflow-tooltip />
            <el-table-column prop="deptName" label="受理部门" width="140" show-overflow-tooltip />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="cqStatusTag(row.status)" size="small">{{ complaintStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="160" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="goComplaintDetail(row)">查看</el-button>
                <el-button v-if="row.status === 'completed' && !row.rating" size="small" type="warning" link @click="rateComplaint(row)">评价</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="tab-pagination" v-if="cqTotal > cqQuery.size">
            <el-pagination v-model:current-page="cqQuery.page" :total="cqTotal" :page-size="cqQuery.size" layout="total,prev,pager,next" @current-change="loadComplaints" small />
          </div>
        </el-tab-pane>

        <!-- ===== 我的证件 ===== -->
        <el-tab-pane label="我的证件" name="certificates">
          <div class="cert-grid" v-if="certificates.length > 0">
            <div v-for="cert in certificates" :key="cert.id" class="cert-card" @click="viewCert(cert)">
              <div class="cert-icon">
                <img :src="CERTIFICATE_SEAL" alt="证件" class="cert-seal-img" />
              </div>
              <div class="cert-info">
                <h4>{{ cert.certName }}</h4>
                <p>{{ cert.certNo }}</p>
                <span class="cert-from">{{ cert.issueDept || '成都市政务服务中心' }}</span>
              </div>
              <div class="cert-status-group">
                <el-tag :type="certStatusType(cert.status)" size="small" effect="dark">{{ certStatusLabel(cert.status) }}</el-tag>
                <el-tag v-if="cert.isExpired" type="danger" size="small" effect="plain">已过期</el-tag>
                <el-tag v-else type="success" size="small" effect="plain">有效</el-tag>
              </div>
            </div>
          </div>
          <EmptyState v-else description="暂无证件" />
        </el-tab-pane>

        <!-- ===== 我的收藏 ===== -->
        <el-tab-pane label="我的收藏" name="favorites">
          <div class="fav-list" v-if="favorites.length > 0">
            <div v-for="fav in favorites" :key="fav.id" class="fav-card" @click="goItemDetail(fav.itemId)">
              <div class="fav-main">
                <div class="fav-title-row">
                  <h4>{{ fav.itemName }}</h4>
                  <el-tag size="small" effect="plain">{{ fav.categoryName || '其他' }}</el-tag>
                </div>
                <p class="fav-desc">{{ fav.description || '暂无描述' }}</p>
                <div class="fav-meta">
                  <span><el-icon><OfficeBuilding /></el-icon> {{ fav.deptName || '政务服务中心' }}</span>
                  <span><el-icon><Clock /></el-icon> {{ fav.processingTime || '5个工作日' }}</span>
                  <span class="fav-time">收藏于 {{ formatDate(fav.createTime) }}</span>
                </div>
              </div>
              <div class="fav-actions" @click.stop>
                <el-button size="small" type="primary" @click="goItemDetail(fav.itemId)">查看详情</el-button>
                <el-button size="small" type="danger" plain @click="removeFavorite(fav.itemId)">取消收藏</el-button>
              </div>
            </div>
          </div>
          <EmptyState v-else description="暂无收藏，去便民服务收藏感兴趣的事项吧" />
        </el-tab-pane>

        <!-- ===== 消息通知 ===== -->
        <el-tab-pane label="消息通知" name="notifications">
          <div class="tab-toolbar">
            <span class="addr-tip">系统将推送办件进度、证件状态等通知消息</span>
            <el-button size="small" type="primary" @click="handleMarkAllRead" :disabled="unreadCount === 0">全部已读</el-button>
          </div>
          <div class="notify-list" v-if="notifications.length > 0">
            <div v-for="n in notifications" :key="n.id" class="notify-item" :class="{ unread: !n.isRead }">
              <div class="notify-dot" :class="{ unread: !n.isRead }"></div>
              <div class="notify-content">
                <div class="notify-title-row">
                  <span class="notify-title">{{ n.title }}</span>
                  <el-tag v-if="!n.isRead" size="small" type="danger" effect="dark">未读</el-tag>
                  <el-tag v-else size="small" type="info" effect="plain">已读</el-tag>
                </div>
                <p class="notify-text">{{ n.content }}</p>
                <div class="notify-meta">
                  <span class="notify-time">{{ formatDate(n.createTime) }}</span>
                  <el-button v-if="!n.isRead" size="small" type="primary" link @click="handleMarkRead(n)">标为已读</el-button>
                </div>
              </div>
            </div>
          </div>
          <EmptyState v-else description="暂无消息通知" />
        </el-tab-pane>

        <!-- ===== 邮寄地址 ===== -->
        <el-tab-pane label="邮寄地址" name="addresses">
          <div class="tab-toolbar">
            <span class="addr-tip">可用于接收政务办理结果的邮寄，最多添加5个地址</span>
            <el-button type="primary" size="small" @click="openAddrDialog()"><el-icon><Plus /></el-icon>添加地址</el-button>
          </div>
          <div class="addr-list" v-if="addresses.length > 0">
            <div v-for="addr in addresses" :key="addr.id" class="addr-card" :class="{ default: addr.isDefault }">
              <div class="addr-header">
                <div class="addr-contact">
                  <span class="addr-name">{{ addr.contactName }}</span>
                  <span class="addr-phone">{{ addr.contactPhone }}</span>
                </div>
                <div class="addr-tags">
                  <el-tag v-if="addr.addressTag" size="small" effect="plain">{{ addr.addressTag }}</el-tag>
                  <el-tag v-if="addr.isDefault" size="small" type="danger" effect="dark">默认</el-tag>
                </div>
              </div>
              <div class="addr-body">{{ addr.province }}{{ addr.city }}{{ addr.district }} {{ addr.detailAddress }}</div>
              <div class="addr-postal" v-if="addr.postalCode">邮编：{{ addr.postalCode }}</div>
              <div class="addr-actions">
                <el-button size="small" link type="primary" @click="openAddrDialog(addr)">编辑</el-button>
                <el-button v-if="!addr.isDefault" size="small" link type="warning" @click="handleSetDefault(addr.id)">设为默认</el-button>
                <el-button size="small" link type="danger" @click="handleDeleteAddr(addr.id)">删除</el-button>
              </div>
            </div>
          </div>
          <EmptyState v-else description="暂无邮寄地址，请添加一个地址" :size="100" />

          <!-- 地址弹窗 -->
          <el-dialog v-model="addrDialogVisible" :title="editingAddr ? '编辑地址' : '添加邮寄地址'" width="520px" destroy-on-close>
            <el-form ref="addrFormRef" :model="addrForm" :rules="addrRules" label-width="80px">
              <el-form-item label="收件人" prop="contactName">
                <el-input v-model="addrForm.contactName" placeholder="请输入收件人姓名" maxlength="20" />
              </el-form-item>
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input v-model="addrForm.contactPhone" placeholder="请输入联系电话" maxlength="11" />
              </el-form-item>
              <el-form-item label="所在地区" prop="region">
                <el-cascader v-model="addrForm.region" :options="regionData" :props="{ expandTrigger: 'hover', emitPath: true }" placeholder="省/市/区" clearable filterable style="width:100%" />
              </el-form-item>
              <el-form-item label="详细地址" prop="detailAddress">
                <el-input v-model="addrForm.detailAddress" type="textarea" :rows="2" placeholder="街道、楼栋、门牌号" maxlength="100" />
              </el-form-item>
              <el-form-item label="邮政编码">
                <el-input v-model="addrForm.postalCode" placeholder="邮政编码（选填）" maxlength="6" />
              </el-form-item>
              <el-form-item label="地址标签">
                <el-radio-group v-model="addrForm.addressTag">
                  <el-radio value="家">家</el-radio><el-radio value="公司">公司</el-radio>
                  <el-radio value="学校">学校</el-radio><el-radio value="其他">其他</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="addrDialogVisible = false">取消</el-button>
              <el-button type="primary" :loading="addrSaving" @click="saveAddress">保存</el-button>
            </template>
          </el-dialog>
        </el-tab-pane>

        <!-- ===== 个人资料 ===== -->
        <el-tab-pane label="个人资料" name="profile">
          <el-tabs v-model="infoTab" type="border-card" class="info-subtabs">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="90px" style="max-width:480px">
                <el-form-item label="姓名">
                  <el-input v-model="infoForm.realName" disabled />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="saveInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px" style="max-width:480px">
                <el-form-item label="旧密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" placeholder="6-20位新密码" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="savePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
      </el-tabs>
    </main>
   </div>

  <!-- 证件详情弹窗 -->
  <el-dialog v-model="certDetailVisible" title="证件详情" width="720px" class="cert-detail-dialog">
    <div v-if="certDetail" class="cert-detail">
      <!-- 证件头部 -->
      <div class="cert-detail-header">
        <img :src="CERTIFICATE_SEAL" alt="证件" class="cert-detail-seal" />
        <div class="cert-detail-title">
          <h3>{{ certDetail.certName }}</h3>
          <div class="cert-detail-tags">
            <el-tag :type="certStatusType(certDetail.status)" size="small" effect="dark">{{ certStatusLabel(certDetail.status) }}</el-tag>
            <el-tag v-if="certDetail.isExpired" type="danger" size="small" effect="plain">已过期</el-tag>
            <el-tag v-else type="success" size="small" effect="plain">有效</el-tag>
          </div>
        </div>
      </div>

      <!-- 基本信息 -->
      <div class="cert-section">
        <div class="cert-section-title"><el-icon><Document /></el-icon> 基本信息</div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="证件编号">{{ certDetail.certNo }}</el-descriptions-item>
          <el-descriptions-item label="持证人">{{ certDetail.holderName || userStore.realName }}</el-descriptions-item>
          <el-descriptions-item label="发证机关">{{ certDetail.issueDept || '成都市政务服务中心' }}</el-descriptions-item>
          <el-descriptions-item label="办理部门">{{ certDetail.deptName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发证日期">{{ certDetail.issueDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="有效期至">{{ certDetail.expireDate || '长期' }}</el-descriptions-item>
          <el-descriptions-item label="办理事项">{{ certDetail.itemName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联工单">{{ certDetail.orderNo || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 电子证照 -->
      <div class="cert-section" v-if="certDetail.electronicCertUrl">
        <div class="cert-section-title"><el-icon><Medal /></el-icon> 电子证照</div>
        <div class="electronic-cert-area">
          <img :src="certDetail.electronicCertUrl" alt="电子证照" class="electronic-cert-img" @click="previewCertImage" />
          <div class="electronic-cert-actions">
            <el-button type="primary" size="small" @click="previewCertImage">
              <el-icon style="margin-right:4px"><Search /></el-icon> 查看大图
            </el-button>
            <el-button size="small" @click="downloadCertImage">
              <el-icon style="margin-right:4px"><Edit /></el-icon> 下载
            </el-button>
          </div>
        </div>
      </div>
      <div class="cert-section" v-else>
        <div class="cert-section-title"><el-icon><Medal /></el-icon> 电子证照</div>
        <div class="cert-empty-tip">电子证照正在生成中，请稍后查看</div>
      </div>

      <!-- 邮寄信息 -->
      <div class="cert-section" v-if="certDetail.deliveryInfo">
        <div class="cert-section-title"><el-icon><HomeFilled /></el-icon> 邮寄信息</div>
        <div class="delivery-info-box">
          <div class="delivery-meta">
            <div class="delivery-meta-item">
              <span class="label">快递公司：</span>
              <span class="value">{{ certDetail.deliveryInfo.company || '-' }}</span>
            </div>
            <div class="delivery-meta-item">
              <span class="label">运单号：</span>
              <span class="value tracking-no">{{ certDetail.deliveryInfo.trackingNo || '-' }}</span>
            </div>
            <div class="delivery-meta-item">
              <span class="label">当前状态：</span>
              <el-tag :type="deliveryStatusType(certDetail.deliveryInfo.status)" size="small" effect="dark">
                {{ deliveryStatusLabel(certDetail.deliveryInfo.status) }}
              </el-tag>
            </div>
            <div class="delivery-meta-item" v-if="certDetail.deliveryInfo.recipient">
              <span class="label">签收人：</span>
              <span class="value">{{ certDetail.deliveryInfo.recipient }}</span>
            </div>
            <div class="delivery-meta-item" v-if="certDetail.deliveryInfo.signedTime">
              <span class="label">签收时间：</span>
              <span class="value">{{ certDetail.deliveryInfo.signedTime }}</span>
            </div>
          </div>

          <!-- 物流轨迹 -->
          <div class="delivery-timeline" v-if="certDetail.deliveryInfo.trackingRecords && certDetail.deliveryInfo.trackingRecords.length > 0">
            <div class="timeline-title">物流轨迹</div>
            <el-timeline>
              <el-timeline-item
                v-for="(record, index) in certDetail.deliveryInfo.trackingRecords"
                :key="index"
                :timestamp="record.time"
                :type="index === 0 ? 'success' : 'info'"
                :hollow="index !== 0"
                placement="top"
              >
                {{ record.content }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </div>
      <div class="cert-section" v-else-if="certDetail.status === 'completed'">
        <div class="cert-section-title"><el-icon><HomeFilled /></el-icon> 邮寄信息</div>
        <div class="cert-empty-tip">
          证件已制作完成，请前往政务服务中心窗口领取，或申请邮寄服务。
          <el-button type="primary" size="small" link @click="applyDelivery">申请邮寄</el-button>
        </div>
      </div>
      <div class="cert-section" v-else-if="certDetail.status === 'processing'">
        <div class="cert-section-title"><el-icon><HomeFilled /></el-icon> 邮寄信息</div>
        <div class="cert-empty-tip">证件正在制作中，制作完成后可申请邮寄或窗口领取</div>
      </div>
    </div>
  </el-dialog>

  <!-- 电子证照大图预览 -->
  <el-dialog v-model="certImagePreviewVisible" title="电子证照预览" width="800px" class="cert-preview-dialog" append-to-body>
    <img v-if="certDetail && certDetail.electronicCertUrl" :src="certDetail.electronicCertUrl" alt="电子证照大图" class="cert-preview-img" />
  </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, Edit, Warning, Search, HomeFilled, Plus, Document, Medal, Star, Bell, OfficeBuilding, Clock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getMyApplications, getMyComplaints, rateComplaint as rateComplaintApi, getMyCertificates, updateProfile, changePassword, uploadImage, getUserAddresses, saveUserAddress, updateUserAddress, deleteUserAddress, setDefaultAddress, getUserFavorites, toggleFavorite, getNotifications, getUnreadCount, markRead, markAllRead } from '@/api/index'
import { regionData } from '@/data/region-data'
import dayjs from 'dayjs'
import { DEFAULT_AVATAR, CERTIFICATE_SEAL } from '@/assets/images'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('workorders')

// ========== 通用 ==========
function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-' }

// ========== 我的办件 ==========
const woQuery = reactive({ page: 1, size: 10, status: '' })
const workorders = ref([]), woTotal = ref(0), woLoading = ref(false)
const statusTagType = (s) => {
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'warning', '已办结': 'success', '已驳回': 'danger', '已完成': 'success' }
  return m[s] || 'info'
}
async function loadWorkorders() {
  woLoading.value = true
  try {
    const params = { page: woQuery.page, size: woQuery.size }
    if (woQuery.status) params.status = woQuery.status
    const res = await getMyApplications(params)
    workorders.value = res.data?.records || []
    woTotal.value = res.data?.total || 0
  } catch {} finally { woLoading.value = false }
}
function goWorkorderDetail(row) { router.push(`/workorder/${row.id}/detail`) }

// ========== 我的投诉 ==========
const cqQuery = reactive({ page: 1, size: 10, status: '' })
const complaints = ref([]), cqTotal = ref(0), cqLoading = ref(false)
const complaintStatusLabel = (s) => { const m = { 'pending': '待受理', 'processing': '受理中', 'completed': '已办结', 'rejected': '已驳回' }; return m[s] || s }
const complaintTypeLabel = (t) => { const m = { 'complaint': '投诉', 'suggestion': '建议', 'report': '举报', 'reflection': '反映' }; return m[t] || t }
const cqStatusTag = (s) => {
  const m = { 'pending': 'warning', 'processing': 'primary', 'completed': 'success', 'rejected': 'danger' }
  return m[s] || 'info'
}
const complaintStatusToEng = (s) => { const m = { '待受理': 'pending', '受理中': 'processing', '已办结': 'completed', '已驳回': 'rejected' }; return m[s] || s }
async function loadComplaints() {
  cqLoading.value = true
  try {
    const params = { page: cqQuery.page, size: cqQuery.size }
    if (cqQuery.status) params.status = complaintStatusToEng(cqQuery.status)
    const res = await getMyComplaints(params)
    complaints.value = res.data?.records || []
    cqTotal.value = res.data?.total || 0
  } catch {} finally { cqLoading.value = false }
}
function goComplaintDetail(row) { router.push(`/complaint/detail/${row.id}`) }
async function rateComplaint(row) {
  try {
    const { value: rating } = await ElMessageBox.prompt('请输入评分（1-5星）', '评价投诉', {
      inputValidator: (v) => { const n = +v; return (!v || isNaN(n) || n < 1 || n > 5 || !Number.isInteger(n)) ? '请输入1-5整数' : true }
    })
    const { value: comment } = await ElMessageBox.prompt('评价意见（可选）', '评价投诉', { inputType: 'textarea', confirmButtonText: '提交', cancelButtonText: '跳过' })
    await rateComplaintApi(row.id, { rating: Number(rating), comment: comment || '' })
    ElMessage.success('评价提交成功')
    loadComplaints()
  } catch {}
}

// ========== 我的证件 ==========
const certificates = ref([])
const certDetailVisible = ref(false), certDetail = ref(null)
const certImagePreviewVisible = ref(false)
async function loadCertificates() {
  try {
    const res = await getMyCertificates()
    certificates.value = res.data || []
  } catch {}
}
function viewCert(cert) {
  certDetail.value = cert
  certDetailVisible.value = true
}
function certStatusType(status) {
  const map = { processing: 'info', completed: 'warning', delivered: 'primary', received: 'success' }
  return map[status] || 'info'
}
function certStatusLabel(status) {
  const map = { processing: '制证中', completed: '已制证', delivered: '邮寄中', received: '已签收' }
  return map[status] || status || '未知'
}
function deliveryStatusType(status) {
  const map = { signed: 'success', in_transit: 'primary', pending: 'info' }
  return map[status] || 'info'
}
function deliveryStatusLabel(status) {
  const map = { signed: '已签收', in_transit: '运输中', pending: '待发货' }
  return map[status] || status || '未知'
}
function previewCertImage() {
  certImagePreviewVisible.value = true
}
function downloadCertImage() {
  if (!certDetail.value?.electronicCertUrl) {
    ElMessage.warning('暂无电子证照可下载')
    return
  }
  const link = document.createElement('a')
  link.href = certDetail.value.electronicCertUrl
  link.download = `${certDetail.value.certName}_${certDetail.value.certNo}.png`
  link.target = '_blank'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  ElMessage.success('正在下载电子证照')
}
function applyDelivery() {
  ElMessageBox.alert(
    '邮寄申请已提交，请确认您的邮寄地址无误。证件将在3个工作日内寄出，届时可在此查看物流信息。',
    '邮寄申请',
    { confirmButtonText: '我知道了', type: 'success' }
  )
}

// ========== 我的收藏 ==========
const favorites = ref([])
async function loadFavorites() {
  try {
    const res = await getUserFavorites()
    favorites.value = res.data || []
  } catch {}
}
function goItemDetail(itemId) {
  if (!itemId) return
  router.push(`/service/item/${itemId}`)
}
async function removeFavorite(itemId) {
  try {
    await ElMessageBox.confirm('确定取消收藏该事项？', '提示', { type: 'warning' })
    await toggleFavorite(itemId)
    ElMessage.success('已取消收藏')
    loadFavorites()
  } catch {}
}

// ========== 消息通知 ==========
const notifications = ref([])
const unreadCount = ref(0)
async function loadNotifications() {
  try {
    const res = await getNotifications({ page: 1, size: 50 })
    notifications.value = res.data?.records || res.data || []
    // 同步未读数
    try {
      const uc = await getUnreadCount()
      unreadCount.value = uc.data || 0
    } catch {}
  } catch {}
}
async function handleMarkRead(n) {
  try {
    await markRead(n.id)
    n.isRead = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
    ElMessage.success('已标记为已读')
  } catch {}
}
async function handleMarkAllRead() {
  try {
    await markAllRead()
    notifications.value.forEach(n => { n.isRead = 1 })
    unreadCount.value = 0
    ElMessage.success('全部消息已标记为已读')
  } catch {}
}

// ========== 邮寄地址 ==========
const addresses = ref([])
const addrDialogVisible = ref(false), addrSaving = ref(false)
const editingAddr = ref(null)
const addrFormRef = ref(null)
const addrForm = reactive({ contactName: '', contactPhone: '', region: [], detailAddress: '', postalCode: '', addressTag: '' })
const addrRules = {
  contactName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  region: [{ required: true, message: '请选择所在地区', trigger: 'change' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}
async function loadAddresses() {
  try {
    const res = await getUserAddresses()
    addresses.value = res.data || []
  } catch {}
}
function openAddrDialog(addr) {
  if (addr) {
    editingAddr.value = addr
    addrForm.contactName = addr.contactName
    addrForm.contactPhone = addr.contactPhone
    addrForm.detailAddress = addr.detailAddress
    addrForm.postalCode = addr.postalCode || ''
    addrForm.addressTag = addr.addressTag || ''
    addrForm.region = []
  } else {
    editingAddr.value = null
    Object.assign(addrForm, { contactName: '', contactPhone: '', region: [], detailAddress: '', postalCode: '', addressTag: '' })
  }
  addrDialogVisible.value = true
}
async function saveAddress() {
  if (!addrFormRef.value) return
  await addrFormRef.value.validate(async (valid) => {
    if (!valid) return
    addrSaving.value = true
    try {
      const region = addrForm.region
      let province = '', city = '', district = ''
      let nodes = regionData
      for (const val of region) {
        const node = nodes.find(n => n.value === val)
        if (node) { if (!province) province = node.label; else if (!city) city = node.label; else district = node.label; nodes = node.children || [] }
      }
      const data = {
        ...(editingAddr.value ? { id: editingAddr.value.id } : {}),
        contactName: addrForm.contactName, contactPhone: addrForm.contactPhone,
        province, city, district,
        detailAddress: addrForm.detailAddress, postalCode: addrForm.postalCode,
        addressTag: addrForm.addressTag
      }
      if (editingAddr.value) await updateUserAddress(data)
      else await saveUserAddress(data)
      ElMessage.success(editingAddr.value ? '地址修改成功' : '地址添加成功')
      addrDialogVisible.value = false
      loadAddresses()
    } catch { ElMessage.error('保存失败') }
    finally { addrSaving.value = false }
  })
}
async function handleSetDefault(id) {
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    loadAddresses()
  } catch { ElMessage.error('设置失败') }
}
async function handleDeleteAddr(id) {
  try {
    await ElMessageBox.confirm('确定删除该邮寄地址？', '提示', { type: 'warning' })
    await deleteUserAddress(id)
    ElMessage.success('删除成功')
    loadAddresses()
  } catch {}
}

// ========== 个人资料 ==========
const infoTab = ref('info')
const infoFormRef = ref(null), infoLoading = ref(false)
const infoForm = reactive({ realName: userStore.realName, phone: userStore.userInfo?.phone || '', email: userStore.userInfo?.email || '' })
const infoRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}
async function saveInfo() {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    infoLoading.value = true
    try {
      await updateProfile({ phone: infoForm.phone, email: infoForm.email })
      ElMessage.success('保存成功')
      await userStore.getUserInfo()
    } catch {} finally { infoLoading.value = false }
  })
}
// 修改密码
const pwdFormRef = ref(null), pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: (r, v, c) => v !== pwdForm.newPassword ? c(new Error('两次密码不一致')) : c(), trigger: 'blur' }]
}
async function savePassword() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdLoading.value = true
    try {
      await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
      ElMessage.success('密码修改成功')
      pwdForm.oldPassword = ''; pwdForm.newPassword = ''; pwdForm.confirmPassword = ''
      pwdFormRef.value?.resetFields()
    } catch {} finally { pwdLoading.value = false }
  })
}

// 头像
function beforeAvatarUpload(f) {
  const ok = ['image/jpeg','image/png'].includes(f.type) && f.size / 1024 / 1024 < 2
  if (!ok) ElMessage.error('仅支持jpg/png且不超过2MB')
  return ok
}
async function handleAvatarUpload({ file }) {
  try { await uploadImage(file); ElMessage.success('头像更新成功'); await userStore.getUserInfo() } catch {}
}

onMounted(() => {
  // 检查是否登录，未登录则提示并跳转
  if (!userStore.isLoggedIn) {
    ElMessageBox.alert('请先登录后再访问个人中心', '提示', {
      confirmButtonText: '去登录',
      showCancelButton: true,
      cancelButtonText: '返回首页',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {
      router.push('/portal')
    })
    return
  }
  
  loadWorkorders()
  loadComplaints()
  loadCertificates()
  loadAddresses()
  loadFavorites()
  loadNotifications()
})
</script>

<style scoped>
.profile-page { width: 100%; }
.profile-center { display: flex; gap: 24px; max-width: 1200px; margin: 0 auto; }
/* 左侧 */
.profile-sidebar { width: 240px; flex-shrink: 0; }
.user-card { background: #fff; border-radius: 12px; padding: 24px 16px; text-align: center; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.user-card .el-avatar { margin-bottom: 8px; }
.avatar-tip { font-size: 12px; color: #3b82f6; cursor: pointer; margin-top: 4px; }
.user-name { font-size: 18px; font-weight: 600; color: #1f2937; margin: 8px 0 4px; }
.user-info-list { margin-top: 16px; text-align: left; }
.info-li { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f3f4f6; font-size: 13px; }
.info-li:last-child { border-bottom: none; }
.il { color: #6b7280; } .iv { color: #1f2937; font-weight: 500; }

.quick-actions { background: #fff; border-radius: 12px; padding: 16px; margin-top: 12px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.qa-title { font-size: 14px; font-weight: 600; color: #1f2937; margin-bottom: 10px; }
.qa-btn { display: flex; align-items: center; gap: 8px; padding: 10px 12px; border-radius: 8px; font-size: 13px; color: #4b5563; text-decoration: none; transition: .15s; margin-bottom: 2px; }
.qa-btn:hover { background: #f0f5ff; color: #1a56db; }

/* 右侧 */
.profile-main { flex: 1; min-width: 0; background: #fff; border-radius: 12px; padding: 20px 24px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); min-height: 500px; }
.profile-tabs { --el-tabs-header-height: 44px; }
.tab-toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; flex-wrap: wrap; gap: 8px; }
.tab-pagination { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 统计概览 */
.stats-overview {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all .2s;
  border: 1px solid transparent;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
.stat-icon {
  width: 38px; height: 38px;
  border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 18px;
  flex-shrink: 0;
}
.stat-meta { min-width: 0; }
.stat-num { font-size: 22px; font-weight: 700; color: #1f2937; line-height: 1.1; }
.stat-label { font-size: 12px; color: #6b7280; margin-top: 2px; }
.stat-workorder { background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%); }
.stat-workorder .stat-icon { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
.stat-cert { background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%); }
.stat-cert .stat-icon { background: linear-gradient(135deg, #10b981, #047857); }
.stat-complaint { background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%); }
.stat-complaint .stat-icon { background: linear-gradient(135deg, #f97316, #c2410c); }
.stat-favorite { background: linear-gradient(135deg, #fefce8 0%, #fef9c3 100%); }
.stat-favorite .stat-icon { background: linear-gradient(135deg, #eab308, #a16207); }
.stat-notify { background: linear-gradient(135deg, #fdf2f8 0%, #fce7f3 100%); }
.stat-notify .stat-icon { background: linear-gradient(135deg, #ec4899, #be185d); }

/* 我的收藏 */
.fav-list { display: flex; flex-direction: column; gap: 12px; }
.fav-card {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px; border: 1px solid #e8ecf1; border-radius: 10px;
  cursor: pointer; transition: .15s; gap: 12px;
}
.fav-card:hover { border-color: #1a56db; box-shadow: 0 2px 12px rgba(26,86,219,0.08); }
.fav-main { flex: 1; min-width: 0; }
.fav-title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.fav-title-row h4 { font-size: 15px; color: #1f2937; margin: 0; }
.fav-desc { font-size: 13px; color: #6b7280; margin: 0 0 8px; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.fav-meta { display: flex; flex-wrap: wrap; gap: 16px; font-size: 12px; color: #9ca3af; }
.fav-meta span { display: inline-flex; align-items: center; gap: 4px; }
.fav-meta .fav-time { color: #9ca3af; }
.fav-actions { display: flex; flex-direction: column; gap: 6px; flex-shrink: 0; }

/* 消息通知 */
.notify-list { display: flex; flex-direction: column; gap: 10px; }
.notify-item {
  display: flex; gap: 12px;
  padding: 14px 16px; border-radius: 10px;
  background: #f8fafc; border: 1px solid #e8ecf1;
  transition: .15s;
}
.notify-item.unread { background: #fffbf0; border-color: #fde68a; }
.notify-item:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.notify-dot { width: 8px; height: 8px; border-radius: 50%; background: #d1d5db; margin-top: 7px; flex-shrink: 0; }
.notify-dot.unread { background: #ef4444; box-shadow: 0 0 0 3px rgba(239,68,68,0.15); }
.notify-content { flex: 1; min-width: 0; }
.notify-title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.notify-title { font-size: 14px; font-weight: 600; color: #1f2937; }
.notify-text { font-size: 13px; color: #4b5563; margin: 0 0 6px; line-height: 1.5; }
.notify-meta { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #9ca3af; }
.notify-time { }

/* 证件网格 */
.cert-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px; }
.cert-card { display: flex; align-items: center; gap: 14px; padding: 20px; border: 1px solid #e8ecf1; border-radius: 10px; cursor: pointer; transition: all .2s; }
.cert-card:hover { border-color: #1a56db; box-shadow: 0 2px 12px rgba(26,86,219,0.1); }
.cert-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; overflow: hidden; flex-shrink: 0; }
.cert-seal-img { width: 100%; height: 100%; object-fit: cover; border-radius: 12px; }
.cert-info { flex: 1; min-width: 0; }
.cert-info h4 { font-size: 15px; color: #1f2937; margin: 0 0 4px; }
.cert-info p { font-size: 13px; color: #6b7280; margin: 0 0 4px; font-family: monospace; }
.cert-from { font-size: 12px; color: #9ca3af; }
.cert-status-group { display: flex; flex-direction: column; gap: 4px; align-items: flex-end; flex-shrink: 0; }

/* 邮寄地址 */
.addr-tip { font-size: 13px; color: #9ca3af; }
.addr-list { display: flex; flex-wrap: wrap; gap: 14px; }
.addr-card { width: calc(50% - 7px); min-width: 280px; padding: 16px; border: 1px solid #e8ecf1; border-radius: 10px; transition: .15s; }
.addr-card.default { border-color: #1a56db; background: #fafbff; }
.addr-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.addr-contact { display: flex; gap: 12px; }
.addr-name { font-size: 15px; font-weight: 600; color: #1f2937; }
.addr-phone { font-size: 14px; color: #6b7280; }
.addr-tags { display: flex; gap: 4px; }
.addr-body { font-size: 13px; color: #4b5563; margin-bottom: 4px; line-height: 1.5; }
.addr-postal { font-size: 12px; color: #9ca3af; margin-bottom: 8px; }
.addr-actions { display: flex; gap: 8px; }

/* 资料子tab */
.info-subtabs { border: none !important; box-shadow: none !important; }

/* 证件详情弹窗 */
.cert-detail-dialog .el-dialog__body { padding: 12px 24px 24px; }
.cert-detail-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; padding-bottom: 20px; border-bottom: 1px solid #f0f0f0; }
.cert-detail-title { flex: 1; }
.cert-detail-title h3 { font-size: 20px; color: #1f2937; margin: 0 0 8px; }
.cert-detail-tags { display: flex; gap: 6px; }
.cert-detail-seal { width: 64px; height: 64px; object-fit: cover; border-radius: 12px; flex-shrink: 0; }
.cert-section { margin-bottom: 24px; }
.cert-section-title { display: flex; align-items: center; gap: 6px; font-size: 15px; font-weight: 600; color: #1f2937; margin-bottom: 12px; padding-left: 8px; border-left: 3px solid #1a56db; }
.cert-empty-tip { padding: 16px 20px; background: #f8fafc; border-radius: 8px; border: 1px dashed #d1d5db; font-size: 13px; color: #6b7280; line-height: 1.8; }

/* 电子证照 */
.electronic-cert-area { display: flex; flex-direction: column; align-items: center; gap: 12px; }
.electronic-cert-img { max-width: 100%; max-height: 240px; border-radius: 8px; border: 2px solid #e8ecf1; cursor: pointer; transition: .2s; }
.electronic-cert-img:hover { border-color: #1a56db; box-shadow: 0 2px 12px rgba(26,86,219,0.15); }
.electronic-cert-actions { display: flex; gap: 10px; }

/* 邮寄信息 */
.delivery-info-box { background: #f8fafc; border-radius: 10px; padding: 20px; border: 1px solid #e8ecf1; }
.delivery-meta { display: grid; grid-template-columns: 1fr 1fr; gap: 12px 24px; margin-bottom: 20px; }
.delivery-meta-item { display: flex; align-items: center; gap: 6px; font-size: 14px; }
.delivery-meta-item .label { color: #6b7280; flex-shrink: 0; }
.delivery-meta-item .value { color: #1f2937; font-weight: 500; }
.delivery-meta-item .value.tracking-no { font-family: monospace; }
.delivery-timeline { border-top: 1px solid #e8ecf1; padding-top: 16px; }
.timeline-title { font-size: 14px; font-weight: 600; color: #1f2937; margin-bottom: 12px; }
.delivery-timeline .el-timeline { padding-left: 0; }
.delivery-timeline :deep(.el-timeline-item__timestamp) { font-size: 12px; color: #9ca3af; }

/* 证件大图预览 */
.cert-preview-dialog .el-dialog__body { padding: 16px; text-align: center; }
.cert-preview-img { max-width: 100%; border-radius: 8px; box-shadow: 0 2px 16px rgba(0,0,0,0.1); }

@media (max-width: 768px) {
  .profile-center { flex-direction: column; }
  .profile-sidebar { width: 100%; }
  .addr-card { width: 100%; }
  .cert-grid { grid-template-columns: 1fr; }
  .stats-overview { grid-template-columns: repeat(2, 1fr); }
  .fav-card { flex-direction: column; align-items: stretch; }
  .fav-actions { flex-direction: row; }
}
</style>
