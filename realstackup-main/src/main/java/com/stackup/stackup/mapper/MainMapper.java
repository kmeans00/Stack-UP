package com.stackup.stackup.mapper;

import com.stackup.stackup.domain.*;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

// 이게 DAO 임

/**
 * DB 접근을 위한 MyBatis Mapper 인터페이스
 * - SQL은 resources/mapper/MainMapper.xml에 정의되어 있음
 * - 여기에 메서드만 선언하고, 실제 SQL은 XML에서 작성
 */
@Mapper
public interface MainMapper {
    User login(@Param("userId") String userId, @Param("userPwd") String userPwd);
    User findByUserId(String userId);

    List<Product> getAllLectures();
    List<Product> filterLecture(@Param("category") String category, @Param("keyword") String keyword);
    void deleteLecture(int pdNum);
    void insertLecture(Product product);
    void updateLecture(Product product);

    void insertOrder(Order order);
    void insertOrderDetail(OrderDetail detail);
    int checkPay(@Param("userId") String userId, @Param("pdNum") int pdNum);

    List<Order> getOrdersByUserId(String userId);
    List<Product> getProductsByTid(String tid);

    int checkTidExists(String tid);

    void insertCompany(Company company);

    // 아이디 중복확인
    boolean isUserIdDuplicate(@Param("userId") String userId);

    // 회원가입
    void insertUser(User user);
    void insertSocialUser(User user);

    // 기업 아이디 중복확인
    boolean isCoIdDuplicate(String coId);

    // 기업 회원가입
    Company cologin(@Param("coId") String coId, @Param("coPwd") String coPwd, @Param("BNo") String BNo);
    Company findByCoId(String coId);
    Company selectCompanyById(String coId);
    Company selectCompanyByCnt(String coCnt);
    void updateUserById(User user);  // MyBatis 매퍼 XML의 updateUserById 쿼리와 연결
    void updateCompany(Company company);

    // 유저 정보 가져오기
    User selectUserById(String userId);
    User selectUserByCnt(String userCnt);
    // 이메일 인증용 유저 정보 조회
    User findUserByInfo(@Param("userName") String userName, @Param("userBirth") String userBirth, @Param("userTel") String userTel, @Param("userEmail") String userEmail);
    List<Integer> checkPayLecture(@Param("userId") String userId);


    List<User> findAllUsers();
    void deleteUser(String userId);
    List<Company> findAllCompanies();
    void deleteCompany(String coId);
    List<Company> findAllCompanyRequest();
    void acceptCompany(String coId);
    void refuseCompany(String coId);
    List<User> findAllUsersChange();
    void changeInstructor(String coId);
    void refuseInstructor(String coId);

    List<Project> findAllProjects();
    void registerProject(Project project);
    Project findProjectByNum(int pjNum);
    void modifyProject(Project project);
    void deleteProject(int pjNum);

    List<Hire> findAllHiresIng(String today);
    List<Hire> findAllHiresEnd(String today);
    void registerHire(Hire hire);
    Hire showHireContent(int hrNum);
    String findCoSize(String coId);
    String findBNm(String coId);
    void modifyHireContent(Hire hire);
    void deleteHireContent(int hrNum);

    // 유저 페이지 별로 가져오기 (특정 userId 제외)
    List<User> getUsersByPage(
                              @Param("offset") int offset,
                              @Param("limit") int limit);
    // 전체 유저 수 가져오기
    int countUsers();

    // 유저 페이지 별로 가져오기 (특정 userId 제외)
    List<Company> getCompanyByPage(
                              @Param("offset") int offset,
                              @Param("limit") int limit);
    // 전체 유저 수 가져오기
    int countCompany();

    // 강의번호로 찾기
    Product findLectureByPdNum(@Param("pdNum") int pdNum);

    // 북마크 저장하기
    void insertInterest(Interest interest);

    // 북마크 삭제하기
    void deleteInterest(Interest interest);

    // 북마크 가져오기
    List<Interest> getInterestsByType(@Param("userId") String userId, @Param("type") int type);

    // 7일동안의 일간 신규회원 등록 수 가져오기
    List<Map<String, Object>> sevenDaysUserRegister();

    // 7일동안의 일간 신규기업 등록 수 가져오기
    List<Map<String, Object>> sevenDaysCompanyRegister();

    // 일반회원 비밀번호 확인
    int checkPassword(@Param("userId") String userId, @Param("userPwd") String userPwd);
    // 기업회원 비밀번호 확인
    int checkCompanyPassword(@Param("coId") String coId, @Param("coPwd") String coPwd);

    // 유저 업데이트
    void updateUser(User user);

    // 유저 삭제
    void deleteUserById(String userId);
    void deleteUserInterestsByUserId(String userId);
    void deleteCommentsByUserId(String userId);
    void deleteBoardsByUserId(String userId);


    // 유저 검색
    List<User> searchUsers(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);
    int countSearchedUsers(@Param("keyword") String keyword);

    // 비밀번호 업데이트
    void updatePassword(@Param("userId") String userId, @Param("userPwd") String userPwd);

    // 기업비밀번호 업데이트
    void updateCompanyPassword(@Param("coId") String coId, @Param("newPassword") String newPassword);

    // 기업 삭제
    void deleteCompanyCommentsByCompanyId(@Param("coId") String coId);
    void deleteCompanyBoardsByCompanyId(@Param("coId") String coId);
    void deleteHireByCompanyId(@Param("coId") String coId);
    void deleteCompanyById(@Param("coId") String coId);

    // 기업 검색
    List<Company> searchCompanies(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
    int countSearchedCompanies(@Param("keyword") String keyword);

    // 일반 회원 성별 회원수
    Map<String,Object> totalUserGenderCount();

    // 기업 규모별 회원 수
    Map<String,Object> totalCompanySizeCount();

    //오늘 수익 가져오기
    Integer todayTotalProfit();

    // 어제 수익 가져오기
    Integer yesterdayTotalProfit();

    // 그제 대비 전 날 수익률
    Integer beforeYesterdayTotalProfit();

    // 일주일동안의 일별 수익 가져오기
    List<Map<String,Object>> weekTotalProfit();

    // 특정 유저 ID로 주문 삭제
    void deleteOrdersByUserId(String userId);

    // 특정 유저 ID로 주문 상세 삭제
    void deleteOrderDetailsByUserId(String userId);

    // 특정 유저 ID로 게시글 삭제
    void deleteBoardByUserId(String userId);

    // 특정 유저 ID로 프로젝트 삭제
    void deleteProjectsByUserId(String userId);

    //채용 공고 지원 여부 확인하기
    int checkHireApplied(String haUserId, String haCoId, int haHrNum);

    //회사 이름으로 아이디 찾기
    String findCoIdByBNm(String bNm);

    //채용 지원 시 지원 내역 저장
    void applyHire( String haUserId, String haCoId, int haHrNum);

    //프로젝트 지원 여부 확인
    int checkProjectApplied(String paUserId, String paWriterId, int paPjNum);

    //프로젝트 지원 시 지원 내역 저장
    void applyProject(String paUserId, String paWriterId, int paPjNum);

    //기업 당 현재 채용 중인 공고 수
    Integer countCompanyRegister(String coId);

    //기업 본인이 올린 채용 공고 리스트
    List<Hire> getHiresByCompany(String coId);

    //내가 올린 프로젝트
    List<Project> myProjects(String userId);

    //내가 지원한 프로젝트
    List<Project> myApplyProjects(String userId);

    // 유저가 현재 지원한 공고 수
    Integer countUserRegister(String coId);

    // 유저가 지원한 채용 공고 정보
    List<Hire> selectOngoingHiresByUserId(@Param("userId") String userId);

    // 비밀번호 암호화
    List<Company> findAllCompaniesY();

    void updateCompanyPasswordY(Company company);

    // 일반 사용자 전체 조회
    List<User> findAllUsersY();

    // 일반 사용자 비밀번호 업데이트
    void updateUserPasswordY(User user);

    // 각 공고별 지원자 수
    int getApplyCountByHrNum(int hrNum);

    // 프로젝트 지원자 목록
    List<User> findProjectApplicant(int pjNum);

    // 채용 공고 지원자 목록
    List<User> findHireApplicant(int hrNum);


    // 커뮤니티 관련
    // 게시판(Main)

    // 게시글 등록
    void writePost(BoardPost post);

    // 게시글 수정
    void modifyPost(BoardPost post);

    // 게시글 삭제
    void deletePost(@Param("boardNum") int boardNum);

    // 게시글 전체 수
    int getBoardCount();

    // 페이징된 게시글 목록 조회
    List<BoardPost> getPostsByPaging(
            @Param("startRow") int startRow,
            @Param("pageSize") int pageSize
    );

    // 검색된 게시글 목록 페이징
     List<BoardPost> searchPostListPaging(@Param("keyword") String keyword,
                                     @Param("startRow") int startRow,
                                     @Param("pageSize") int pageSize);
    int countSearchResult(@Param("keyword") String keyword);

    // 게시글 상세 조회
    BoardPost getPostById(@Param("boardNum") int boardNum);

    // 조회수 증가
    void incrementBoardClickCnt(@Param("boardNum") int boardNum);

    // 다음 게시글 조회
    BoardPost getNextPost(@Param("boardNum") int boardNum);

    // 이전 게시글 조회
    BoardPost getPrevPost(@Param("boardNum") int boardNum);

    // 댓글(Comment)

    // 게시글의 전체 댓글 조회
    List<Comment> getCommentsById(@Param("boardNum") int boardNum);

    // 댓글 조회
    Comment getCommentById(int cmId);

    // 페이징된 댓글 목록
    List<Comment> getCommentsByPaging(
            @Param("boardNum") int boardNum,
            @Param("commentStartRow") int commentStartRow,
            @Param("commentPageSize") int commentPageSize
    );

    // 댓글 등록
    void insertComment(Comment comment);

    // 댓글 삭제 (작성자 아이디 일치 시 삭제)
    void deleteComment(
            @Param("cmId") int cmId,
            @Param("cmWriteId") String cmWriteId
    );

    // 댓글 전체삭제 (게시글 삭제용)
    void deleteCommentsByBoardNum(int boardNum);

    // 댓글 개수 반환
    int getCommentCount(@Param("boardNum") int boardNum);

    // 좋아요(Like)

    // 좋아요 여부 확인
    boolean hasUserLiked(
            @Param("boardNum") int boardNum,
            @Param("userId") String userId,
            @Param("coId") String coId
    );

    // 좋아요 추가
    void addLike(
            @Param("boardNum") int boardNum,
            @Param("userId") String userId,
            @Param("coId") String coId
    );

    // 좋아요 숫자 업데이트
    void updateLikeCount(@Param("boardNum") int boardNum, @Param("likeCnt") int likeCnt);

    // 좋아요 취소
    void cancelLike(
            @Param("boardNum") int boardNum,
            @Param("userId") String userId,
            @Param("coId") String coId
    );

    // 좋아요 수 가져오기
    int getLikeCount(@Param("boardNum") int boardNum);

    // 일반 회원 프로필 이미지 가져오기
    String getUserImgByUserId(String userId);

    //기업 회원 프로필 이미지 가져오기
    String getCoImgByCoId(String coId);

}