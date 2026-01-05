package com.stackup.stackup.controller;

import com.stackup.stackup.domain.*;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.FileUploadService;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class BoardController {

    private final MainMapper mainMapper;
    private final FileUploadService fileUploadService;

    // GET 커뮤니티 메인 페이지 요청
    @GetMapping("/board/main")
    public String boardMainPage(
            @RequestParam(defaultValue = "1") int pageNum,
            HttpSession session
    ) {
        int pageSize = 10;
        int pageBlock = 5;
        int totalCount = mainMapper.getBoardCount();
        int pageCount = (int) Math.ceil((double) totalCount / pageSize);
        int startRow = (pageNum - 1) * pageSize;

        int startPage = ((pageNum - 1) / pageBlock) * pageBlock + 1;
        int endPage = Math.min(startPage + pageBlock - 1, pageCount);

        List<BoardPost> boards = mainMapper.getPostsByPaging(startRow, pageSize);

        // 댓글 개수 세기, 프로필 이미지 가져오기
        for (BoardPost post : boards) {
            int commentCnt = mainMapper.getCommentsById(post.getBoardNum()).size();
            post.setCommentCnt(commentCnt);
            if(post.getUserType().equals("1") || post.getUserType().equals("3")){
                post.setProfileImg(mainMapper.getUserImgByUserId(post.getUserId()));
            }else if(post.getUserType().equals("2")){
                post.setProfileImg(mainMapper.getCoImgByCoId(post.getCoId()));
            }
        }

        session.setAttribute("postList", boards);
        session.setAttribute("count", totalCount);
        session.setAttribute("currentPage", pageNum);
        session.setAttribute("startPage", startPage);
        session.setAttribute("endPage", endPage);
        session.setAttribute("pageBlock", pageBlock);
        session.setAttribute("pageCount", pageCount);

        return "boardmain";
    }

    // GET 게시판 검색 기능
    @GetMapping("/board/search")
    public String searchBoard(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            HttpSession session,
            Model model
    ) {
        int pageSize = 10;
        int pageBlock = 5;
        int totalCount = mainMapper.countSearchResult(keyword);
        int pageCount = (int) Math.ceil((double) totalCount / pageSize);
        int startRow = (pageNum - 1) * pageSize;

        int startPage = ((pageNum - 1) / pageBlock) * pageBlock + 1;
        int endPage = Math.min(startPage + pageBlock - 1, pageCount);

        List<BoardPost> searchList = mainMapper.searchPostListPaging(keyword, startRow, pageSize)
                .stream()
                .filter(Objects::nonNull) // null 제거
                .collect(Collectors.toList());
/*
        // 댓글 수 계산
        for (BoardPost post : searchList) {
            int commentCnt = mainMapper.getCommentsById(post.getBoardNum()).size();
            post.setCommentCnt(commentCnt);
        }

*/
        // 댓글 개수 세기, 프로필 이미지 가져오기
        for (BoardPost post : searchList) {
            int commentCnt = mainMapper.getCommentsById(post.getBoardNum()).size();
            post.setCommentCnt(commentCnt);
            if(post.getUserType().equals("1") || post.getUserType().equals("3")){
                post.setProfileImg(mainMapper.getUserImgByUserId(post.getUserId()));
            }else if(post.getUserType().equals("2")){
                post.setProfileImg(mainMapper.getCoImgByCoId(post.getCoId()));
            }
        }

        // 세션에 저장
        session.setAttribute("postList", searchList);
        session.setAttribute("count", totalCount);
        session.setAttribute("currentPage", pageNum);
        session.setAttribute("startPage", startPage);
        session.setAttribute("endPage", endPage);
        session.setAttribute("pageCount", pageCount);

        // 현재 페이지 저장함 pageNum 찍으려고
        model.addAttribute("currentPage", pageNum);

        // Thymeleaf 렌더링용 모델 추가
        model.addAttribute("postList", searchList);
        model.addAttribute("count", totalCount);
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("pageCount", pageCount);
        model.addAttribute("keyword", keyword);

        return "boardmain"; // 게시판 메인으로 이동
    }

    // GET 커뮤니티 글쓰기 페이지 요청
    @GetMapping("/board/write")
    public String boardWritePage(HttpSession session) {
        if (session.getAttribute("formData") != null) {
            session.setAttribute("board", session.getAttribute("formData"));
        } else {
            session.setAttribute("board", new Board());
        }
        session.removeAttribute("formData");
        return "boardwrite";
    }

    // POST 커뮤니티 게시글 등록 처리
    @PostMapping("/board/write")
    public String boardWriteSubmit(
            @RequestParam String boardName,
            @RequestParam String boardContent,
            @SessionAttribute(value = "loginUser", required = false) User loginUser,
            @SessionAttribute(value = "loginCompany", required = false) Company loginCompany,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        boolean noTitle = boardName == null || boardName.trim().isEmpty();
        boolean noContent = boardContent == null || boardContent.trim().isEmpty() || boardContent.equals("<p><br></p>");

        if (noTitle || noContent) {
            if (noTitle && noContent) {
                redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000001"));
                redirectAttributes.addFlashAttribute("errorField", "all"); // 둘 다 비었을 때
            } else if (noTitle) {
                redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000002"));
                redirectAttributes.addFlashAttribute("errorField", "boardName");
            } else {
                redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000003"));
                redirectAttributes.addFlashAttribute("errorField", "boardContent");
            }

            Board form = new Board();
            form.setBoardName(boardName);
            form.setBoardContent(boardContent);
            session.setAttribute("formData", form);
            return "redirect:/board/write";
        }

        BoardPost post = new BoardPost();
        post.setBoardName(boardName);
        post.setBoardContent(boardContent);
        post.setBoardRegDate(LocalDateTime.now());
        post.setBoardLikeCnt(0);
        post.setBoardClickCnt(0);

        if (loginUser != null) {
            post.setBoardWriter(loginUser.getUserName());
            post.setUserType("1");
            post.setUserId(loginUser.getUserId());
        } else if (loginCompany != null) {
            post.setBoardWriter(loginCompany.getBNm());
            post.setUserType("2");
            post.setCoId(loginCompany.getCoId());
        } else {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000005"));  // 사용자 정보 누락
            return "redirect:/board/write";
        }

        mainMapper.writePost(post);
        return "redirect:/board/main";
    }

    // GET 글 상세 페이지 요청
    @GetMapping("/board/view/{boardNum}")
    public String boardViewPage(
            @PathVariable int boardNum,
            @RequestParam(defaultValue = "1") int commentPageNum,
            @RequestParam(required = false, defaultValue = "1") int pageNum,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        // 세션에서 사용자 정보 조회
        BoardPost post = mainMapper.getPostById(boardNum);
        if (post == null) return "redirect:/error";

        // 작성자 프로필 이미지 가져오기
        if(post.getUserType().equals("1") || post.getUserType().equals("3")){
            post.setProfileImg(mainMapper.getUserImgByUserId(post.getUserId()));
        }else if(post.getUserType().equals("2")){
            post.setProfileImg(mainMapper.getCoImgByCoId(post.getCoId()));
        }

        // 로그인 사용자 정보 확인
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        // 로그
        log.debug("현재 로그인 유저: {}, 기업: {}",
                loginUser != null ? loginUser.getUserId() : null,
                loginCompany != null ? loginCompany.getCoId() : null);

        // 개인회원/기업회원 식별자 및 타입 정의
        String viewerId = null;
        String viewerType = null;

        if (loginUser != null) {
            viewerId = loginUser.getUserId();
            viewerType = "user"; // 개인회원
        } else if (loginCompany != null) {
            viewerId = loginCompany.getCoId();
            viewerType = "company"; // 기업회원
        } else {
            // 비로그인 사용자 처리: IP 또는 세션 ID 기반으로 처리하거나, 조회수 증가 제외 가능
            return "boardview"; // 혹은 다른 방식으로 예외 처리
        }

        // 쿠키 이름: 유저타입 + 유저아이디 + 게시글 번호
        final String VIEWED_POST_COOKIE = "viewedPost_" + viewerType + "_" + viewerId + "_" + boardNum;

        // 기존 쿠키 확인
        Cookie postViewCookie = WebUtils.getCookie(request, VIEWED_POST_COOKIE);

        // 쿠키가 없을 경우에만 조회수 증가
        if (postViewCookie == null) {
            // DB에서 조회수 증가
            mainMapper.incrementBoardClickCnt(boardNum);

            // 새 쿠키 생성
            Cookie newCookie = new Cookie(VIEWED_POST_COOKIE, "true");
            newCookie.setMaxAge(86400);     // 24시간 제한
            newCookie.setHttpOnly(true);    // JavaScript에서 접근 제한
            newCookie.setPath("/");         // 모든 경로에 유효
            response.addCookie(newCookie);  // 응답에 쿠키 추가함
        }

        // 댓글 페이징
        int commentPageSize = 7;
        int commentPageBlock = 5;
        int commentCount = mainMapper.getCommentCount(boardNum);
        int commentPageCount = (int) Math.ceil((double) commentCount / commentPageSize);
        int commentStartRow = (commentPageNum - 1) * commentPageSize;
        int commentStartPage = ((commentPageNum - 1) / commentPageBlock) * commentPageBlock + 1;
        int commentEndPage = Math.min(commentStartPage + commentPageBlock - 1, commentPageCount);

        // 댓글 리스트
        List<Comment> comments = Optional.ofNullable(mainMapper.getCommentsByPaging(boardNum, commentStartRow, commentPageSize))
                .orElseGet(ArrayList::new)
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if(comments == null) {
            comments = new ArrayList<>();
        }   // null이면 안되니까 빈 리스트라도 넘기기

        // 댓글 작성자 프로필 사진 띄우기
        // 댓글 디버깅 코드 추가
        for (Comment comment : comments) {
            log.debug("댓글 디버깅 - cmId: {}, userType: {}, cmWriteId: {}", comment.getCmId(), comment.getUserType(), comment.getCmWriteId());

            if (comment.getUserType() == 1) {
                User user = mainMapper.findByUserId(comment.getCmWriteId());
                if (user != null && user.getUserImg() != null) {
                    comment.setProfileImg("/" + user.getUserImg());
                }
            } else if (comment.getUserType() == 2) {
                Company company = mainMapper.findByCoId(comment.getCmWriteId());
                if (company != null && company.getCoLogo() != null) {
                    comment.setProfileImg("/" + company.getCoLogo());
                }
            }
        }

        // 로그
        log.debug("게시글 userId: {}, coId: {}, userType: {}", post.getUserId(), post.getCoId(), post.getUserType());

        // 이전글 다음글
        BoardPost prevPost = mainMapper.getPrevPost(boardNum);
        BoardPost nextPost = mainMapper.getNextPost(boardNum);

        session.setAttribute("post", post);
        model.addAttribute("post", post);

        session.setAttribute("boardListPageNum", pageNum);
        session.setAttribute("currentPage", pageNum);
        session.setAttribute("comments", comments);
        session.setAttribute("commentCount", commentCount);
        session.setAttribute("currentCommentPage", commentPageNum);
        session.setAttribute("commentStartPage", commentStartPage);
        session.setAttribute("commentEndPage", commentEndPage);
        session.setAttribute("commentPageBlock", commentPageBlock);
        session.setAttribute("commentPageCount", commentPageCount);
        session.setAttribute("prevPost", prevPost);
        session.setAttribute("nextPost", nextPost);

        // 좋아요 여부 확인
        boolean liked = false;

        if (loginUser != null || loginCompany != null) {
            String userId = loginUser != null ? loginUser.getUserId() : null;
            String coId = loginCompany != null ? loginCompany.getCoId() : null;
            liked = mainMapper.hasUserLiked(boardNum, userId, coId);
        }
        session.setAttribute("liked", liked);

        return "boardview";
    }

    // 좋아요 여부를 조회하는 API
    @GetMapping("/board/like/status")
    @ResponseBody
    public Map<String, Object> checkLikeStatus(@RequestParam("boardNum") int boardNum, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        String userId = loginUser != null ? loginUser.getUserId() : null;
        String coId = loginCompany != null ? loginCompany.getCoId() : null;

        if (userId == null && coId == null) {
            result.put("liked", false);
            return result;
        }

        boolean liked = mainMapper.hasUserLiked(boardNum, userId, coId);
        result.put("liked", liked);
        return result;
    }

    // GET 게시글 수정 페이지 요청
    @GetMapping("/board/modify/{boardNum}")
    public String boardModifyPage(@PathVariable int boardNum, HttpSession session, RedirectAttributes redirectAttributes) {
        BoardPost post = mainMapper.getPostById(boardNum);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000007"));
            return "redirect:/board/main";
        }
        session.setAttribute("board", post);
        return "boardmodify";
    }

    // POST 게시글 수정 처리
    @PostMapping("/board/modify")
    public String modifyBoard(
            @RequestParam("boardNum") int boardNum,
            @RequestParam("boardName") String boardName,
            @RequestParam("boardContent") String boardContent,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        // 기존 게시글 존재 여부 확인
        BoardPost existingPost = mainMapper.getPostById(boardNum);
        if (existingPost == null) {
            // 게시글이 존재하지 않을 경우
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000010"));  // 게시글 없음
            return "redirect:/board/main";
        }

        // 로그인 사용자 정보 조회
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        String userId = loginUser != null ? loginUser.getUserId() : null;
        String coId = loginCompany != null ? loginCompany.getCoId() : null;

        // 로그인 정보 확인
        if (userId == null && coId == null) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000004"));  // 로그인 정보 없음
            return "redirect:/login";
        }

        // 게시글 작성자 본인인지 확인
        boolean isUserOwner = existingPost.getUserId() != null
                && existingPost.getUserId().equals(userId)
                && "1".equals(existingPost.getUserType());

        boolean isCompanyOwner = existingPost.getCoId() != null
                && existingPost.getCoId().equals(coId)
                && "2".equals(existingPost.getUserType());

        if (!isUserOwner && !isCompanyOwner) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("B0000008"));  // 권한 없음
            return "redirect:/board/view/" + boardNum;
        }

        // 제목 및 내용 유효성 검사
        boolean noTitle = boardName == null || boardName.trim().isEmpty();
        boolean noContent = boardContent == null || boardContent.trim().isEmpty() || boardContent.equals("<p><br></p>");

        if (noTitle || noContent) {
            // 에러 메시지와 필드 정보 설정 → 뷰에서 조건별 오류 출력 용도
            if (noTitle && noContent) {
                session.setAttribute("error", RespCodeUtil.getMessage("B0000001"));
                session.setAttribute("errorField", "all");
            } else if (noTitle) {
                session.setAttribute("error", RespCodeUtil.getMessage("B0000002"));
                session.setAttribute("errorField", "boardName");
            } else {
                session.setAttribute("error", RespCodeUtil.getMessage("B0000003"));
                session.setAttribute("errorField", "boardContent");
            }
            // 다시 해당 게시글 보기 페이지로 리다이렉트 (수정 폼 포함됨)
            return "redirect:/board/modify/" + boardNum;
        }

        // 유효성 검사 통과 시 수정 내용 반영
        existingPost.setBoardName(boardName);
        existingPost.setBoardContent(boardContent);

        // DB 업데이트
        mainMapper.modifyPost(existingPost);

        // 수정 완료 후 해당 게시글 상세 보기로 이동
        return "redirect:/board/view/" + boardNum;
    }

    // POST 게시글 삭제 처리
    @PostMapping("/board/delete")
    public String deleteBoard(
            @RequestParam("boardNum") int boardNum,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        String currentUserId = loginUser != null ? loginUser.getUserId() : null;
        String currentCoId = loginCompany != null ? loginCompany.getCoId() : null;

        BoardPost post = mainMapper.getPostById(boardNum);

        // 게시글 작성자 본인인지 확인
        if ((post.getUserId() != null && post.getUserId().equals(currentUserId) && "1".equals(post.getUserType())) ||
                (post.getCoId() != null && post.getCoId().equals(currentCoId) && "2".equals(post.getUserType()))) {
            mainMapper.deleteCommentsByBoardNum(boardNum);
            mainMapper.deletePost(boardNum);
        }
        return "redirect:/board/main";
    }

    // POST 댓글 등록
    @PostMapping("/board/comment")
    public String insertComment(
            @RequestParam("boardNum") int boardNum,
            @RequestParam("cmContent") String cmContent,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        Comment comment = new Comment();
        comment.setBoardNum(boardNum);
        comment.setCmContent(cmContent);
        comment.setCmRegDt(LocalDateTime.now());

        if (loginUser != null) {
            comment.setUserType(1);
            comment.setCmWriteId(loginUser.getUserId());
            comment.setCmWriteName(loginUser.getUserName());
        } else if (loginCompany != null) {
            comment.setUserType(2);
            comment.setCmWriteId(loginCompany.getCoId());
            comment.setCmWriteName(loginCompany.getBNm());
        } else {
            // 로그인 상태가 아닌 경우 → 로그인 페이지로 리다이렉트 또는 에러 처리
            return "redirect:/login";
        }

        // 댓글 등록
        mainMapper.insertComment(comment);

        // 마지막 페이지 계산
        int commentCount = mainMapper.getCommentCount(boardNum);
        int pageSize = 7;   // 한 페이지에 보여줄 댓글 수
        int lastPageNum = (int) Math.ceil((double) commentCount / pageSize);

        return "redirect:/board/view/" + boardNum + "?commentPageNum=" + lastPageNum;
    }

    // POST 댓글 삭제
    @PostMapping("/board/comment/delete")
    public String deleteComment(
            @RequestParam("cmId") int cmId,
            @RequestParam("boardNum") int boardNum,
            HttpSession session
    ) {
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        String currentUserId = null;
        String currentCoId = null;

        if (loginUser != null) {
            currentUserId = loginUser.getUserId();
        } else if (loginCompany != null) {
            currentCoId = loginCompany.getCoId();
        }

        Comment comment = mainMapper.getCommentById(cmId);


        // 댓글 작성자 본인인지 확인
        if (comment != null) {
            String writerId = comment.getCmWriteId();
            int writerType = comment.getUserType();

            if ((writerType == 1 && writerId.equals(currentUserId)) ||
                    (writerType == 2 && writerId.equals(currentCoId))) {
                mainMapper.deleteComment(cmId, writerId);
            }
        }
        return "redirect:/board/view/" + boardNum;
    }

    // POST 게시글 좋아요 기능
    @Transactional
    @PostMapping("/board/like")
    public ResponseEntity<Map<String, Object>> likePost(
            @RequestParam("boardNum") int boardNum,
            HttpSession session
    ) {
        Map<String, Object> response = new HashMap<>();

        // 세션에서 loginUser 또는 loginCompany 꺼내기
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        String userId = null;
        String coId = null;

        if (loginUser != null) {
            userId = loginUser.getUserId();
        } else if (loginCompany != null) {
            coId = loginCompany.getCoId();
        }

        // 로그인 여부 체크
        if ((userId == null && coId == null) || (userId != null && coId != null)) {
            response.put("error", RespCodeUtil.getMessage("B0000007")); // 로그인되지 않음 또는 중복 로그인
            return ResponseEntity.badRequest().body(response);
        }

        // 이름도 꺼냄
        String userName = (loginUser != null) ? loginUser.getUserName() : null;
        String bNm = (loginCompany != null) ? loginCompany.getBNm() : null;

        // 이름 누락 체크
        if ((userId != null && (userName == null || userName.isBlank())) ||
                (coId != null && (bNm == null || bNm.isBlank()))) {
            response.put("error", RespCodeUtil.getMessage("B0000005")); // 사용자 정보 누락
            return ResponseEntity.badRequest().body(response);
        }

        boolean alreadyLiked = mainMapper.hasUserLiked(boardNum, userId, coId);
        if (alreadyLiked) {
            mainMapper.cancelLike(boardNum, userId, coId);
        } else {
            mainMapper.addLike(boardNum, userId, coId);
        }

        int newLikeCnt = mainMapper.getLikeCount(boardNum);
        mainMapper.updateLikeCount(boardNum, newLikeCnt);

        response.put("likeCnt", newLikeCnt);
        response.put("liked", !alreadyLiked);
        return ResponseEntity.ok(response);
    }
}