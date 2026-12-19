package com.trolygiaovien.data.local

import com.trolygiaovien.data.local.dao.ClassroomDao
import com.trolygiaovien.data.local.dao.StudentDao
import com.trolygiaovien.data.local.dao.SubjectDao
import com.trolygiaovien.data.local.dao.TimetableDao
import com.trolygiaovien.data.local.entity.ClassroomEntity
import com.trolygiaovien.data.local.entity.StudentEntity
import com.trolygiaovien.data.local.entity.SubjectEntity
import com.trolygiaovien.data.local.entity.TimetableEntity

object SeedDataLoader {

    suspend fun populateInitialData(
        classroomDao: ClassroomDao,
        studentDao: StudentDao,
        subjectDao: SubjectDao,
        timetableDao: TimetableDao
    ) {
        // 1. Populate Classroom & 12 Real Students if empty
        if (classroomDao.getClassroomCount() == 0) {
            val classId = classroomDao.insertClassroom(
                ClassroomEntity(
                    className = "Lớp 3A6",
                    schoolYear = "2024 - 2025",
                    gradeLevel = 3,
                    totalStudents = 12
                )
            )

            val realStudents = listOf(
                StudentEntity(classId = classId, studentCode = "HS3A6_01", fullName = "Võ Ngọc Kim Chi", gender = "Nữ", dateOfBirth = "05/07/2015", placeOfBirth = "Bệnh viện đa khoa Đồng Tháp, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0813507768", parentName = "Võ Văn Toàn", parentPhone = "0813507768", isMonitor = true),
                StudentEntity(classId = classId, studentCode = "HS3A6_02", fullName = "Lê Thị Diệu", gender = "Nữ", dateOfBirth = "23/05/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Long Thạnh, Xã Long Phú Thuận, Đồng Tháp", phone = "0358571127", parentName = "Lâm Thị Ngọc Liền", parentPhone = "0358571127"),
                StudentEntity(classId = classId, studentCode = "HS3A6_03", fullName = "Trần Gia Duy", gender = "Nam", dateOfBirth = "27/04/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0328352835", parentName = "Võ Thị Ngà", parentPhone = "0328352835", notes = "HS có khó khăn học tập"),
                StudentEntity(classId = classId, studentCode = "HS3A6_04", fullName = "Trần Nguyễn Khả Hân", gender = "Nữ", dateOfBirth = "06/08/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Long Thạnh, Xã Long Phú Thuận, Đồng Tháp", phone = "0384480893", parentName = "Nguyễn Thị Vàng", parentPhone = "0384480893"),
                StudentEntity(classId = classId, studentCode = "HS3A6_05", fullName = "Trần Thị Kim Hân", gender = "Nữ", dateOfBirth = "11/05/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0867654089", parentName = "Dương Thị Mộng Quyền", parentPhone = "0867654089"),
                StudentEntity(classId = classId, studentCode = "HS3A6_06", fullName = "Huỳnh Phi Học", gender = "Nam", dateOfBirth = "16/06/2018", placeOfBirth = "Bệnh viện đa khoa, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Tân Long, Đồng Tháp", phone = "0339361129", parentName = "Lý Thị Diễm Kiều", parentPhone = "0339361129"),
                StudentEntity(classId = classId, studentCode = "HS3A6_07", fullName = "Huỳnh Nguyễn Bảo Ngọc", gender = "Nữ", dateOfBirth = "20/10/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Tân Châu, tỉnh An Giang", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0917659228", parentName = "Nguyễn Thị Mai", parentPhone = "0917659228"),
                StudentEntity(classId = classId, studentCode = "HS3A6_08", fullName = "Lý Nguyễn Anh Thư", gender = "Nữ", dateOfBirth = "22/09/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0858098821", parentName = "Nguyễn Thị Trúc Mai", parentPhone = "0858098821"),
                StudentEntity(classId = classId, studentCode = "HS3A6_09", fullName = "Trần Văn Trấn", gender = "Nam", dateOfBirth = "11/02/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0793353291", parentName = "Nguyễn Thị Diễm My", parentPhone = "0793353291", notes = "HS có khó khăn học tập"),
                StudentEntity(classId = classId, studentCode = "HS3A6_10", fullName = "Hồ Thị Tường Vy", gender = "Nữ", dateOfBirth = "09/04/2017", placeOfBirth = "Phường Cai Lậy, Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0379233050", parentName = "Hồ Thị Nu", parentPhone = "0379233050", notes = "HS chỉ có mẹ"),
                StudentEntity(classId = classId, studentCode = "HS3A6_11", fullName = "Nguyễn Tuấn Vỹ", gender = "Nam", dateOfBirth = "28/02/2018", placeOfBirth = "Bệnh viện đa khoa khu vực Hồng Ngự, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi A, Xã Long Phú Thuận, Đồng Tháp", phone = "0358533420", parentName = "Phạm Thị Lệ Trinh", parentPhone = "0358533420"),
                StudentEntity(classId = classId, studentCode = "HS3A6_12", fullName = "Tô Ngọc Yến", gender = "Nữ", dateOfBirth = "11/12/2018", placeOfBirth = "Bệnh viện đa khoa, tỉnh Đồng Tháp", ethnicity = "Kinh", address = "Ấp Phú Lợi B, Xã Long Phú Thuận, Đồng Tháp", phone = "0343425014", parentName = "Lê Thanh Tuyền", parentPhone = "0343425014", notes = "HS có khó khăn học tập")
            )
            studentDao.insertStudents(realStudents)

            val subjects = listOf(
                SubjectEntity(subjectCode = "TOAN", subjectName = "Toán"),
                SubjectEntity(subjectCode = "TV", subjectName = "Tiếng Việt"),
                SubjectEntity(subjectCode = "TA", subjectName = "Tiếng Anh"),
                SubjectEntity(subjectCode = "TNXH", subjectName = "Tự nhiên & Xã hội"),
                SubjectEntity(subjectCode = "DD", subjectName = "Đạo đức"),
                SubjectEntity(subjectCode = "AN", subjectName = "Âm nhạc"),
                SubjectEntity(subjectCode = "MT", subjectName = "Mỹ thuật"),
                SubjectEntity(subjectCode = "GDTC", subjectName = "Giáo dục thể chất"),
                SubjectEntity(subjectCode = "THCN", subjectName = "Tin học & Công nghệ"),
                SubjectEntity(subjectCode = "HDTN", subjectName = "Hoạt động trải nghiệm")
            )
            subjectDao.insertSubjects(subjects)
        }

        // 2. Populate Official Weekly Timetable for Class 3A6 (THOIKHAOBIEU_TU05_10.md) if empty
        if (timetableDao.getTimetableCount() == 0) {
            val timetable = mutableListOf<TimetableEntity>()

            // THỨ HAI (dayOfWeek = 2)
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "MORNING", periodIndex = 1, subjectName = "Hoạt động trải nghiệm", className = "Lớp 3A6", topicName = "Sinh hoạt dưới cờ"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "MORNING", periodIndex = 2, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Tập đọc"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "MORNING", periodIndex = 3, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Việt ngữ"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "MORNING", periodIndex = 4, subjectName = "Toán", className = "Lớp 3A6", topicName = "Ôn tập phép tính"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 2, subjectName = "TC - TV", className = "Lớp 3A6", topicName = "Luyện đọc & viết tăng cường"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 3, subjectName = "Tự nhiên & Xã hội", className = "Lớp 3A6", topicName = "Họ hàng nội ngoại"))
            timetable.add(TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 4, subjectName = "TC - Toán", className = "Lớp 3A6", topicName = "Luyện giải bài tập Toán"))

            // THỨ BA (dayOfWeek = 3)
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "MORNING", periodIndex = 1, subjectName = "Toán", className = "Lớp 3A6", topicName = "Cộng trừ số có 3 chữ số"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "MORNING", periodIndex = 2, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Chính tả"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "MORNING", periodIndex = 3, subjectName = "Tự nhiên & Xã hội", className = "Lớp 3A6", topicName = "Trường học của em"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "MORNING", periodIndex = 4, subjectName = "Tiếng Anh", className = "Lớp 3A6", topicName = "Unit 1: Lesson 1"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "AFTERNOON", periodIndex = 2, subjectName = "Giáo dục thể chất", className = "Lớp 3A6", topicName = "Đội hình đội ngũ"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "AFTERNOON", periodIndex = 3, subjectName = "Tin học", className = "Lớp 3A6", topicName = "Khám phá máy tính"))
            timetable.add(TimetableEntity(dayOfWeek = 3, session = "AFTERNOON", periodIndex = 4, subjectName = "Tiếng Anh", className = "Lớp 3A6", topicName = "Unit 1: Lesson 2"))

            // THỨ TƯ (dayOfWeek = 4)
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "MORNING", periodIndex = 1, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Luyện từ và câu"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "MORNING", periodIndex = 2, subjectName = "Âm nhạc", className = "Lớp 3A6", topicName = "Học hát bài mới"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "MORNING", periodIndex = 3, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Tập làm văn"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "MORNING", periodIndex = 4, subjectName = "Toán", className = "Lớp 3A6", topicName = "Bảng nhân & bảng chia"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "AFTERNOON", periodIndex = 2, subjectName = "Đạo đức", className = "Lớp 3A6", topicName = "Kính trọng thầy cô"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "AFTERNOON", periodIndex = 3, subjectName = "TC - TV", className = "Lớp 3A6", topicName = "Rèn kỹ năng đọc"))
            timetable.add(TimetableEntity(dayOfWeek = 4, session = "AFTERNOON", periodIndex = 4, subjectName = "Tiếng Anh", className = "Lớp 3A6", topicName = "Unit 1: Review"))

            // THỨ NĂM (dayOfWeek = 5)
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "MORNING", periodIndex = 1, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Tập đọc câu chuyện"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "MORNING", periodIndex = 2, subjectName = "Tiếng Anh", className = "Lớp 3A6", topicName = "Unit 2: Family"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "MORNING", periodIndex = 3, subjectName = "Hoạt động trải nghiệm", className = "Lớp 3A6", topicName = "Trải nghiệm rèn luyện"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "MORNING", periodIndex = 4, subjectName = "Toán", className = "Lớp 3A6", topicName = "Luyện tập hình học"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "AFTERNOON", periodIndex = 2, subjectName = "TC - Toán", className = "Lớp 3A6", topicName = "Giải toán có lời văn"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "AFTERNOON", periodIndex = 3, subjectName = "Công nghệ", className = "Lớp 3A6", topicName = "Sử dụng đồ dùng học tập"))
            timetable.add(TimetableEntity(dayOfWeek = 5, session = "AFTERNOON", periodIndex = 4, subjectName = "Mĩ thuật", className = "Lớp 3A6", topicName = "Vẽ tranh tự chọn"))

            // THỨ SÁU (dayOfWeek = 6)
            timetable.add(TimetableEntity(dayOfWeek = 6, session = "MORNING", periodIndex = 1, subjectName = "Toán", className = "Lớp 3A6", topicName = "Kiểm tra & luyện tập"))
            timetable.add(TimetableEntity(dayOfWeek = 6, session = "MORNING", periodIndex = 2, subjectName = "Tiếng Việt", className = "Lớp 3A6", topicName = "Đọc mở rộng"))
            timetable.add(TimetableEntity(dayOfWeek = 6, session = "MORNING", periodIndex = 3, subjectName = "Giáo dục thể chất", className = "Lớp 3A6", topicName = "Bài tập phát triển chung"))
            timetable.add(TimetableEntity(dayOfWeek = 6, session = "MORNING", periodIndex = 4, subjectName = "Hoạt động trải nghiệm", className = "Lớp 3A6", topicName = "Sinh hoạt lớp cuối tuần"))

            timetableDao.insertTimetable(timetable)
        }
    }
}
