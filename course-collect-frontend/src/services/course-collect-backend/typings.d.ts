declare namespace API {
  type addStudentToClassBatchUsingPOSTParams = {
    /** classId */
    classId: number;
  };

  type BaseResponseBoolean_ = {
    code?: number;
    data?: boolean;
    message?: string;
  };

  type BaseResponseClassInfoVO_ = {
    code?: number;
    data?: ClassInfoVO;
    message?: string;
  };

  type BaseResponseInt_ = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponseListClassInfoVO_ = {
    code?: number;
    data?: ClassInfoVO[];
    message?: string;
  };

  type BaseResponseListCourseInfoVO_ = {
    code?: number;
    data?: CourseInfoVO[];
    message?: string;
  };

  type BaseResponseListStudentSubmissionVO_ = {
    code?: number;
    data?: StudentSubmissionVO[];
    message?: string;
  };

  type BaseResponseListSubmissionVO_ = {
    code?: number;
    data?: SubmissionVO[];
    message?: string;
  };

  type BaseResponseLong_ = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponsePageClassInfoVO_ = {
    code?: number;
    data?: PageClassInfoVO_;
    message?: string;
  };

  type BaseResponsePageCourseInfoVO_ = {
    code?: number;
    data?: PageCourseInfoVO_;
    message?: string;
  };

  type BaseResponsePageStudent_ = {
    code?: number;
    data?: PageStudent_;
    message?: string;
  };

  type BaseResponsePageStudentVO_ = {
    code?: number;
    data?: PageStudentVO_;
    message?: string;
  };

  type BaseResponseString_ = {
    code?: number;
    data?: string;
    message?: string;
  };

  type BaseResponseStudent_ = {
    code?: number;
    data?: Student;
    message?: string;
  };

  type BaseResponseStudentVO_ = {
    code?: number;
    data?: StudentVO;
    message?: string;
  };

  type ClassInfoAddRequest = {
    className?: string;
  };

  type ClassInfoQueryRequest = {
    className?: string;
    current?: number;
    id?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    stuId?: number;
  };

  type ClassInfoUpdateRequest = {
    className?: string;
    id?: number;
    totalNum?: number;
  };

  type ClassInfoVO = {
    className?: string;
    id?: number;
    stuId?: number;
    totalNum?: number;
  };

  type CourseInfoAddRequest = {
    classId?: number;
    courseDesc?: string;
    courseName?: string;
    courseType?: string;
    expireTime?: string;
    namingFormat?: string;
  };

  type CourseInfoQueryRequest = {
    classId?: number;
    className?: string;
    courseName?: string;
    courseStatus?: string;
    current?: number;
    id?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    stuId?: number;
  };

  type CourseInfoUpdateRequest = {
    expireTime?: string;
    id?: number;
  };

  type CourseInfoVO = {
    classId?: number;
    className?: string;
    courseDesc?: string;
    courseName?: string;
    courseStatus?: string;
    courseType?: string;
    expireTime?: string;
    id?: number;
    namingFormat?: string;
    stuId?: number;
    submittedNum?: number;
  };

  type DeleteRequest = {
    id?: number;
  };

  type downloadZipFileUsingGETParams = {
    /** courseId */
    courseId: number;
  };

  type exportSubmissionUsingGETParams = {
    /** courseId */
    courseId: number;
  };

  type getClassInfoVOByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getClassSubmissionUsingPOSTParams = {
    /** classId */
    classId: number;
  };

  type getCurrentStudentSubmissionUsingGETParams = {
    /** showDay */
    showDay: number;
  };

  type getStudentByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getStudentVOByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type listCourseInfoVOByClassIdUsingGETParams = {
    /** classId */
    classId: number;
  };

  type OrderItem = {
    asc?: boolean;
    column?: string;
  };

  type PageClassInfoVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: ClassInfoVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageCourseInfoVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: CourseInfoVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageStudent_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: Student[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageStudentVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: StudentVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type resetPasswordUsingPUTParams = {
    /** id */
    id: number;
  };

  type Student = {
    avatarUrl?: string;
    createTime?: string;
    id?: number;
    stuName?: string;
    stuNumber?: string;
    stuPassword?: string;
    stuRole?: string;
    updateTime?: string;
  };

  type StudentAddRequest = {
    stuName?: string;
    stuNumber?: string;
  };

  type StudentClassAddRequest = {
    classId?: number;
    stuNumber?: string;
  };

  type StudentClassDeleteRequest = {
    classId?: number;
    stuId?: number;
  };

  type StudentLoginRequest = {
    stuNumber?: string;
    stuPassword?: string;
  };

  type StudentQueryRequest = {
    classId?: number;
    current?: number;
    id?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    stuName?: string;
    stuNumber?: string;
    stuRole?: string;
  };

  type StudentRegisterRequest = {
    checkPassword?: string;
    stuName?: string;
    stuNumber?: string;
    stuPassword?: string;
  };

  type StudentSubmissionVO = {
    id?: number;
    stuName?: string;
    stuNumber?: string;
    submissionMap?: Record<string, any>;
  };

  type StudentUpdateMyRequest = {
    stuPassword?: string;
  };

  type StudentUpdateRequest = {
    id?: number;
    stuName?: string;
    stuNumber?: string;
  };

  type StudentVO = {
    avatarUrl?: string;
    id?: number;
    stuName?: string;
    stuNumber?: string;
    stuRole?: string;
  };

  type SubmissionVO = {
    courseDesc?: string;
    courseId?: number;
    courseName?: string;
    courseStatus?: string;
    courseType?: string;
    expireTime?: string;
    submitStatus?: number;
    submitTime?: string;
  };

  type uploadFileUsingPOSTParams = {
    /** courseId */
    courseId: number;
  };
}
