package react.reply.reply;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import react.reply.comment.CommentRepository;
import react.reply.user.UserEntity;
import react.reply.util.PageMaker;
import react.reply.util.PageVO;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class ReplyService {
  private final ReplyRepository replyRepository;
  private final CommentRepository commentRepository;
  @Value("${file.upload.path}")
  private String uploadPath;

  @Transactional(readOnly = true)
  public PageMaker list(PageVO vo) {
    Page<ReplyEntity> page = null;
    if ("all".equals(vo.getSearchType())) {
      page = replyRepository.findByTitleContainingOrContentContaining(vo.getSearchWord(), vo.getSearchWord(), vo.makePageable());
    } else if ("title".equals(vo.getSearchType())) {
      page = replyRepository.findByTitleContaining(vo.getSearchWord(), vo.makePageable());
    } else if ("content".equals(vo.getSearchType())) {
      page = replyRepository.findByContentContaining(vo.getSearchWord(), vo.makePageable());
    } else {
      page = replyRepository.findAll(vo.makePageable());
    }
    return new PageMaker(page);
  }

  @Transactional
  @PostMapping
  public Map<String, Object> regist(Map map, MultipartFile file) {
    UserEntity userEntity = new UserEntity();
    userEntity.setNo(Integer.parseInt((String)map.get("user_no")));

    ReplyEntity replyEntity = new ReplyEntity();
    replyEntity.setTitle((String)map.get("title"));
    replyEntity.setContent((String)map.get("content"));

    // 첨부파일
    if (file != null && !file.isEmpty()) {
      // 파일명
      String org = file.getOriginalFilename();
      String ext = org.substring(org.lastIndexOf("."));
      String real = System.currentTimeMillis()+ext;
      System.out.println(org);
      System.out.println(real);
      // 파일저장
      String path = uploadPath+"/"+real;
      try {
        file.transferTo(new File(path));
      } catch (Exception e) {}
      replyEntity.setFilename_org(org);
      replyEntity.setFilename_real(real);
    }

    replyEntity.setUser(userEntity);
    ReplyEntity entity = replyRepository.save(replyEntity);
    if (entity != null) {
      entity.setGno(entity.getNo());
      replyRepository.save(entity);
    }
    Map<String, Object> result = new HashMap<>();
    result.put("entity", entity);
    result.put("result", entity == null ? "fail" : "success");
    return result;
  }

  @Transactional(readOnly = true)
  public ReplyEntity view(int no, PageVO vo) {
    ReplyEntity entity = replyRepository.findById(no).get();
    entity.setViewcnt(entity.getViewcnt()+1);
    replyRepository.save(entity);
    return entity;
  }

  public Map<String, Object> delete(int no) {
    replyRepository.deleteById(no);
    commentRepository.deleteByParentno(no);
    Map<String, Object> result = new HashMap<>();
    result.put("result", "success");
    return result;
  }

  @Transactional(readOnly = true)
  public ReplyEntity edit(int no, PageVO vo) {
    ReplyEntity entity = replyRepository.findById(no).get();
    return entity;
  }


  public Map<String, Object> update(int no,Map map, MultipartFile file) {
    //ReplyEntity replyEntity = replyRepo.findById(Integer.parseInt((String)map.get("no"))).get();
    ReplyEntity replyEntity = replyRepository.findById(no).get();
    replyEntity.setTitle((String) map.get("title"));
    replyEntity.setContent((String) map.get("content"));
    if ("ok".equals((String) map.get("fileDel"))) {
      replyEntity.setFilename_org(null);
      replyEntity.setFilename_real(null);
    }

    // 첨부파일
    if (file != null && !file.isEmpty()) {
      // 파일명
      String org = file.getOriginalFilename();
      String ext = org.substring(org.lastIndexOf("."));
      String real = System.currentTimeMillis() + ext;
      System.out.println(org);
      System.out.println(real);
      // 파일저장
      String path = uploadPath + "/" + real;
      try {
        file.transferTo(new File(path));
      } catch (Exception e) {
      }
      replyEntity.setFilename_org(org);
      replyEntity.setFilename_real(real);
    }
    ReplyEntity entity = replyRepository.save(replyEntity);

    Map<String, Object> result = new HashMap<>();
    result.put("entity", entity);
    result.put("result", entity == null ? "fail" : "success");
    return result;
  }

  public Map<String, Object> reply(int no, Map map, MultipartFile file) {
    UserEntity userEntity = new UserEntity();
    userEntity.setNo(Integer.parseInt((String)map.get("user_no")));

    ReplyEntity replyEntity = new ReplyEntity();
    replyEntity.setTitle((String)map.get("title"));
    replyEntity.setContent((String)map.get("content"));

    // 첨부파일
    if (file != null && !file.isEmpty()) {
      // 파일명
      String org = file.getOriginalFilename();
      String ext = org.substring(org.lastIndexOf("."));
      String real = System.currentTimeMillis()+ext;
      System.out.println(org);
      System.out.println(real);
      // 파일저장
      String path = uploadPath+"/"+real;
      try {
        file.transferTo(new File(path));
      } catch (Exception e) {}
      replyEntity.setFilename_org(org);
      replyEntity.setFilename_real(real);
    }

    int gno = Integer.parseInt((String)map.get("gno"));
    int ono = Integer.parseInt((String)map.get("ono"));
    replyEntity.setUser(userEntity);
    replyEntity.setGno(gno);
    replyEntity.setOno(ono+1);
    replyEntity.setNested(Integer.parseInt((String)map.get("nested"))+1);
    replyRepository.updateOno(gno, ono); // 같은 gno중 ono보다 큰 글 +1 처리
    ReplyEntity entity = replyRepository.save(replyEntity);
    Map<String, Object> result = new HashMap<>();
    result.put("entity", entity);
    result.put("result", entity == null ? "fail" : "success");
    return result;
  }
}
