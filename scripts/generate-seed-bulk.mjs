// 生成 db/seed-bulk.sql：在现有 14 名学生基础上扩充到 100 名（新增 86 名），
// 并配套生成房间/床位/住宿/查寝/违纪/报修/费用/访客/卫生及登录账号。
// 运行：node scripts/generate-seed-bulk.mjs
import { writeFileSync, mkdirSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = dirname(fileURLToPath(import.meta.url))
const outPath = join(__dirname, '..', 'db', 'seed-bulk.sql')

// 固定随机种子，保证每次生成结果一致
function mulberry32(seed) {
  return function () {
    seed |= 0; seed = (seed + 0x6D2B79F5) | 0
    let t = Math.imul(seed ^ (seed >>> 15), 1 | seed)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
}
const rand = mulberry32(20261201)
const pick = (arr) => arr[Math.floor(rand() * arr.length)]
const randInt = (min, max) => min + Math.floor(rand() * (max - min + 1))

const SURNAMES = ['王','李','张','刘','陈','杨','赵','黄','周','吴','徐','孙','胡','朱','高','林','何','郭','马','罗','梁','宋','郑','谢','韩','唐','冯','于','董','萧','程','曹','袁','邓','许','傅','沈','曾','彭','吕','苏','卢','蒋','蔡','贾','丁','魏','薛','叶','阎','余','潘','杜','戴','夏','钟','汪','田','任','姜','范','方','石','姚','谭','廖','邹','熊','金','陆','郝','孔','白','崔','康','邱','秦','江','史','顾','侯','邵','孟','龙','段','雷','钱','汤','尹','黎','常','武','乔','贺','赖','龚','文']

const MALE_GIVEN = ['伟','强','磊','军','洋','勇','杰','涛','明','超','刚','平','辉','鹏','飞','鑫','波','斌','宇','浩','凯','健','俊杰','子轩','浩然','雨泽','梓睿','思远','铭泽','天佑','志远','博文','宇航','嘉懿','晨曦','奕辰','沐宸','瑞霖','昊然','景行','绍辉','振国','志强','国栋','建华','海川','泽宇','家豪','骏驰']
const FEMALE_GIVEN = ['芳','娜','敏','静','丽','娟','霞','慧','洁','琳','燕','玲','丹','萍','红','梅','欣怡','梓涵','诗涵','雨桐','思琪','嘉琪','若曦','梦瑶','雪晴','语嫣','芷若','晓彤','佳琪','雅静','晓燕','梦洁','淑华','婷婷','露露','倩倩','莹莹','慧敏','文静','乐瑶','书瑶','紫薇','海燕','春梅','悦然','雨欣','紫萱','安然','嘉怡','梦琪']

const MALE_MAJORS = [
  ['机械工程学院', '机械设计制造', '机设2301'],
  ['机械工程学院', '机械设计制造', '机设2302'],
  ['机械工程学院', '材料成型', '材成2301'],
  ['机械工程学院', '车辆工程', '车辆2301'],
  ['信息工程学院', '计算机科学与技术', '计科2301'],
  ['信息工程学院', '软件工程', '软件2302'],
  ['信息工程学院', '人工智能', '智能2301'],
  ['机械工程学院', '工业设计', '工设2301'],
]
const FEMALE_MAJORS = [
  ['信息工程学院', '软件工程', '软件2301'],
  ['信息工程学院', '软件工程', '软件2302'],
  ['经济管理学院', '工商管理', '工商2301'],
  ['经济管理学院', '会计学', '会计2301'],
  ['机械工程学院', '工业设计', '工设2301'],
  ['信息工程学院', '人工智能', '智能2301'],
]

const MALE_ROOMS = ['103','104','105','106','301','302','303','304','401','402','403']
const FEMALE_ROOMS = ['213','214','215','216','311','312','313','314','411','412','413']

const FAULTS = {
  '水电': ['卫生间水龙头漏水', '墙面插座无电', '日光灯灯管损坏不亮', '洗漱台下水缓慢', '空调出风口异响', '水龙头阀门老化滴水'],
  '家具': ['书桌抽屉滑轨卡住', '衣柜柜门合页损坏', '床铺护栏螺丝松动', '座椅靠背开裂', '储物柜门板脱落'],
  '门锁': ['房门锁芯卡顿难以打开', '宿舍钥匙丢失需要换锁', '门锁把手松动下垂', '门吸脱落'],
  '网络': ['宿舍 WiFi 信号弱', '宽带突然断网无法连接', '网线接口接触不良'],
  '卫浴': ['宿舍下水道堵塞积水', '淋浴喷头出水变小', '卫生间地漏返味'],
}
const WORKER_BY_FAULT = { '水电': '陈师傅', '卫浴': '陈师傅', '家具': '林师傅', '门锁': '林师傅', '网络': '黄师傅' }
const VIOLATIONS = [
  ['违规电器', 5, '没收违规电器，谈话教育'],
  ['夜不归宿', 4, '书面检讨，通报班级'],
  ['室内喧哗', 2, '口头警告'],
  ['晚归', 2, '登记提醒'],
  ['卫生不达标', 3, '责令当日整改'],
]
const VISITOR_REASONS = ['家长送衣物', '同学探望', '家长送生活费', '取送资料', '家长探望', '朋友来访']
const HYGIENE_REMARKS = ['桌面整洁', '地面有杂物', '内务优秀', '物品堆放较多', '保持良好', '已整改', '需继续整理', '阳台通风良好']

const HASH = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi'
const q = (s) => `'${String(s).replace(/'/g, "''")}'`

function makeNames(count, givenPool) {
  const used = new Set()
  const names = []
  let guard = 0
  while (names.length < count && guard < 5000) {
    guard++
    const name = pick(SURNAMES) + pick(givenPool)
    if (!used.has(name)) { used.add(name); names.push(name) }
  }
  return names
}

const males = makeNames(43, MALE_GIVEN)
const females = makeNames(43, FEMALE_GIVEN)

const students = []
const phones = new Set()
function makePhone() {
  let p
  do {
    p = pick(['139','138','137','136']) + String(randInt(10000000, 99999999))
  } while (phones.has(p))
  phones.add(p)
  return p
}

function buildGroup(names, gender, rooms, majorPool, startNo, offset, buildingId) {
  const list = []
  names.forEach((name, i) => {
    const roomNo = rooms[Math.floor(i / 4)]
    const bedNo = `${roomNo}-${(i % 4) + 1}`
    const no = `${startNo}${String(i + 1 + offset).padStart(2, '0')}`
    const [college, major, className] = pick(majorPool)
    list.push({
      gender, name, studentNo: no, college, major, className,
      phone: makePhone(), buildingId, roomNo, bedNo,
      floor: Number(roomNo[0]),
    })
  })
  return list
}

// 现有男生 20230101~0108，从 09 顺延；现有女生 20230201~0206，从 07 顺延
students.push(...buildGroup(males, '男', MALE_ROOMS, MALE_MAJORS, '202301', 8, 1))
students.push(...buildGroup(females, '女', FEMALE_ROOMS, FEMALE_MAJORS, '202302', 6, 2))

const maleRooms = [...new Set(students.filter(s => s.gender === '男').map(s => s.roomNo))]
const femaleRooms = [...new Set(students.filter(s => s.gender === '女').map(s => s.roomNo))]

const lines = []
lines.push('-- =============================================================')
lines.push('-- 批量演示数据（在 dorm.sql、seed-data.sql、seed-users.sql 之后执行一次，勿重复导入）')
lines.push('-- 新增学生 86 名，连同现有共 100 名；配套房间/床位/住宿/查寝/违纪/报修/费用/访客/卫生数据。')
lines.push('-- 密码均为 123456（BCrypt 哈希与 seed-users.sql 一致）。')
lines.push('-- =============================================================')
lines.push('USE dorm;')
lines.push('')

// 1. 房间
lines.push('-- ---------- 新增房间 ----------')
const roomRows = []
;[...maleRooms.map(r => [r, 1]), ...femaleRooms.map(r => [r, 2])].forEach(([roomNo, buildingId]) => {
  roomRows.push(`(${buildingId}, ${q(roomNo)}, ${Number(roomNo[0])}, '四人间', 4, 1, NULL)`)
})
lines.push(`INSERT INTO dorm_room (building_id, room_no, floor, room_type, bed_count, status, remark) VALUES`)
lines.push(roomRows.join(',\n') + ';')
lines.push('')

// 2. 床位
lines.push('-- ---------- 新增床位 ----------')
const bedRows = []
students.forEach(s => bedRows.push(`((SELECT id FROM dorm_room WHERE room_no=${q(s.roomNo)}), ${q(s.bedNo)}, 0, NULL)`))
lines.push(`INSERT INTO dorm_bed (room_id, bed_no, status, remark) VALUES`)
lines.push(bedRows.join(',\n') + ';')
lines.push('')

// 3. 学生档案
lines.push('-- ---------- 新增学生 ----------')
const stuRows = students.map(s =>
  `(${q(s.studentNo)}, ${q(s.name)}, ${q(s.gender)}, ${q(s.college)}, ${q(s.major)}, ${q(s.className)}, ${q(s.phone)}, NULL, '在读', NULL)`)
lines.push(`INSERT INTO student (student_no, name, gender, college, major, class_name, phone, id_card, status, remark) VALUES`)
lines.push(stuRows.join(',\n') + ';')
lines.push('')

// 4. 登录账号
lines.push('-- ---------- 学生登录账号 ----------')
const userRows = students.map(s =>
  `(${q(s.studentNo)}, ${q(HASH)}, ${q(s.name)}, ${q(s.phone)}, 'STUDENT', 1)`)
lines.push(`INSERT INTO sys_user (username, password, real_name, phone, role_code, status) VALUES`)
lines.push(userRows.join(',\n') + ';')
lines.push('')

// 5. 住宿记录
lines.push('-- ---------- 住宿记录 ----------')
const liveRows = students.map(s =>
  `((SELECT id FROM student WHERE student_no=${q(s.studentNo)}), (SELECT id FROM dorm_bed WHERE bed_no=${q(s.bedNo)}), (SELECT id FROM dorm_room WHERE room_no=${q(s.roomNo)}), ${s.buildingId}, '2026-09-01 08:00:00', NULL, 1, NULL)`)
lines.push(`INSERT INTO dorm_live_record (student_id, bed_id, room_id, building_id, check_in_time, check_out_time, status, remark) VALUES`)
lines.push(liveRows.join(',\n') + ';')
lines.push('')

// 6. 查寝记录（约 65% 学生）
lines.push('-- ---------- 查寝记录 ----------')
const inspectRows = []
const inspectResults = ['在寝','在寝','在寝','在寝','在寝','在寝','晚归','夜不归宿','请假']
students.forEach(s => {
  if (rand() < 0.65) {
    const result = pick(inspectResults)
    const day = randInt(20, 30)
    const remark = result === '在寝' ? '' : result === '晚归' ? `23:${randInt(30, 59)} 回寝` : result === '夜不归宿' ? '未归，已联系辅导员' : '病假已报备'
    const inspector = s.buildingId === 1 ? '张宿管' : '李宿管'
    inspectRows.push(`((SELECT id FROM student WHERE student_no=${q(s.studentNo)}), (SELECT id FROM dorm_bed WHERE bed_no=${q(s.bedNo)}), '2026-11-${String(day).padStart(2,'0')}', ${q(result)}, ${q(inspector)}, ${q(remark)})`)
  }
})
if (inspectRows.length) {
  lines.push(`INSERT INTO dorm_inspection (student_id, bed_id, inspect_date, result, inspector, remark) VALUES`)
  lines.push(inspectRows.join(',\n') + ';')
}
lines.push('')

// 7. 违纪记录（约 18% 学生）
lines.push('-- ---------- 违纪记录 ----------')
const violationRows = []
students.forEach(s => {
  if (rand() < 0.18) {
    const [type, points, handle] = pick(VIOLATIONS)
    const day = randInt(22, 30)
    const inspector = s.buildingId === 1 ? '张宿管' : '李宿管'
    violationRows.push(`((SELECT id FROM student WHERE student_no=${q(s.studentNo)}), ${q(type)}, ${points}, ${q(handle)}, '2026-11-${String(day).padStart(2,'0')}', ${q(inspector)})`)
  }
})
if (violationRows.length) {
  lines.push(`INSERT INTO dorm_violation (student_id, type, points, handle_result, record_date, operator) VALUES`)
  lines.push(violationRows.join(',\n') + ';')
}
lines.push('')

// 8. 报修工单（约 24 单）
lines.push('-- ---------- 报修工单 ----------')
const repairRows = []
const repairCandidates = [...students].sort(() => rand() - 0.5).slice(0, 24)
let orderSeq = 11
repairCandidates.forEach(s => {
  const faultType = pick(Object.keys(FAULTS))
  const desc = pick(FAULTS[faultType])
  const status = pick([0, 0, 1, 1, 2, 3])
  const urgency = rand() < 0.25 ? 1 : 0
  const month = rand() < 0.7 ? 11 : 12
  const day = month === 11 ? randInt(20, 30) : 1
  const createTime = `2026-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')} ${String(randInt(8,20)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00`
  const orderNo = `R2026${String(month).padStart(2,'0')}${String(day).padStart(2,'0')}${String(orderSeq++).padStart(3,'0')}`
  let workerName = null, score = null, comment = null, finishTime = 'NULL'
  if (status !== 0) {
    workerName = WORKER_BY_FAULT[faultType]
    if (status === 3) {
      score = pick([4, 5, 5, 5])
      comment = pick(['处理及时，师傅很负责', '维修效果满意', '速度还可以', '问题已解决'])
      finishTime = `'2026-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')} ${String(randInt(10,21)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00'`
    } else if (status === 2) {
      finishTime = `'2026-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')} ${String(randInt(10,21)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00'`
    }
  }
  repairRows.push(`(${q(orderNo)}, (SELECT id FROM dorm_room WHERE room_no=${q(s.roomNo)}), (SELECT id FROM student WHERE student_no=${q(s.studentNo)}), ${q(faultType)}, ${q(desc)}, NULL, ${urgency}, ${status}, NULL, ${workerName ? q(workerName) : 'NULL'}, ${score ?? 'NULL'}, ${comment ? q(comment) : 'NULL'}, ${q(createTime)}, ${finishTime})`)
})
if (repairRows.length) {
  lines.push(`INSERT INTO repair_order (order_no, room_id, student_id, fault_type, description, images, urgency, status, worker_id, worker_name, score, comment, create_time, finish_time) VALUES`)
  lines.push(repairRows.join(',\n') + ';')
}
lines.push('')

// 9. 费用记录（每个新房间 水费 + 电费）
lines.push('-- ---------- 费用记录 ----------')
const feeRows = []
;[...maleRooms, ...femaleRooms].forEach(roomNo => {
  const paid = rand() < 0.6
  const water = (randInt(25, 45) + (rand() < 0.5 ? 0 : 0.5)).toFixed(2)
  const elec = (randInt(55, 110) + (rand() < 0.5 ? 0 : 0.8)).toFixed(2)
  const payTime = paid ? `'2026-11-26 ${String(randInt(9,16)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00'` : 'NULL'
  const remark = paid ? "''" : "'待缴费'"
  feeRows.push(`((SELECT id FROM dorm_room WHERE room_no=${q(roomNo)}), '水费', '2026-11', ${water}, ${paid ? 1 : 0}, ${payTime}, ${remark})`)
  feeRows.push(`((SELECT id FROM dorm_room WHERE room_no=${q(roomNo)}), '电费', '2026-11', ${elec}, ${paid ? 1 : 0}, ${payTime}, ${remark})`)
})
lines.push(`INSERT INTO fee_record (room_id, fee_type, period, amount, pay_status, pay_time, remark) VALUES`)
lines.push(feeRows.join(',\n') + ';')
lines.push('')

// 10. 访客登记（约 18 条）
lines.push('-- ---------- 访客登记 ----------')
const visitorRows = []
const visitorCandidates = [...students].sort(() => rand() - 0.5).slice(0, 18)
visitorCandidates.forEach(s => {
  const vName = pick(SURNAMES) + pick(['家长', '同学'])
  const vPhone = makePhone()
  const day = randInt(26, 30)
  const visitTime = `2026-11-${String(day).padStart(2,'0')} ${String(randInt(9,17)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00`
  const leaveTime = rand() < 0.8 ? `'2026-11-${String(day).padStart(2,'0')} ${String(randInt(10,18)).padStart(2,'0')}:${String(randInt(0,59)).padStart(2,'0')}:00'` : 'NULL'
  const operator = s.buildingId === 1 ? '张宿管' : '李宿管'
  visitorRows.push(`(${q(vName)}, ${q(vPhone)}, (SELECT id FROM student WHERE student_no=${q(s.studentNo)}), ${q(visitTime)}, ${leaveTime}, ${q(pick(VISITOR_REASONS))}, ${q(operator)})`)
})
if (visitorRows.length) {
  lines.push(`INSERT INTO visitor (visitor_name, visitor_phone, student_id, visit_time, leave_time, reason, operator) VALUES`)
  lines.push(visitorRows.join(',\n') + ';')
}
lines.push('')

// 11. 卫生检查（每个新房间一条）
lines.push('-- ---------- 卫生检查 ----------')
const hygieneRows = []
;[...maleRooms, ...femaleRooms].forEach(roomNo => {
  const score = randInt(72, 98)
  const civilized = score >= 90 ? 1 : 0
  const checker = MALE_ROOMS.includes(roomNo) ? '张宿管' : '李宿管'
  hygieneRows.push(`((SELECT id FROM dorm_room WHERE room_no=${q(roomNo)}), '2026-11-30', ${score}, ${q(checker)}, ${q(pick(HYGIENE_REMARKS))}, ${civilized})`)
})
lines.push(`INSERT INTO dorm_hygiene (room_id, check_date, score, checker, remark, civilized) VALUES`)
lines.push(hygieneRows.join(',\n') + ';')
lines.push('')

lines.push('-- 同步新增床位为已住状态')
lines.push(`UPDATE dorm_bed b JOIN dorm_live_record l ON b.id = l.bed_id SET b.status = 1 WHERE l.status = 1;`)
lines.push('')

mkdirSync(dirname(outPath), { recursive: true })
writeFileSync(outPath, lines.join('\n'), 'utf8')
console.log(`generated ${outPath}`)
console.log(`students=${students.length}, rooms=${maleRooms.length + femaleRooms.length}, inspections=${inspectRows.length}, violations=${violationRows.length}, repairs=${repairRows.length}, fees=${feeRows.length}, visitors=${visitorRows.length}`)
