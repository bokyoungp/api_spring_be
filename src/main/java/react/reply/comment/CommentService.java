package react.reply.comment;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import react.reply.user.UserEntity;
import react.reply.util.PageMaker;
import react.reply.util.PageVO;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class CommentService {
  private final CommentRepository commentRepo;

  @Transactional(readOnly = true)
  public PageMaker createPage(int parent_no, PageVO vo) {
    return new PageMaker(commentRepo.findByParentno(parent_no, vo.makePageable(0, "no")));
  }

//  DTO 로 변경해주기
  public Map<String, Object> regist(int parent_no,Map map) {
    UserEntity userEntity = new UserEntity();
    userEntity.setNo((Integer)map.get("user_no"));

    CommentEntity commentEntity = new CommentEntity();
    commentEntity.setContent((String)map.get("content"));
    commentEntity.setParentno(parent_no);
    commentEntity.setUser(userEntity);

    CommentEntity entity = commentRepo.save(commentEntity);
    Map<String, Object> result = new HashMap<>();
    result.put("entity", entity);
    result.put("result", entity == null ? "fail" : "success");
    return result;
  }

  //  DTO 로 변경해주기
  public Map delete(int no, PageVO vo) {
    commentRepo.deleteById(no);
    Map<String, Object> result = new HashMap<>();
    result.put("result", "success");
    return result;
  }

  //  DTO 로 변경해주기
  public Map deleteAll(int parent_no, PageVO vo) {
    commentRepo.deleteByParentno(parent_no);
    Map<String, Object> result = new HashMap<>();
    result.put("result", "success");
    return result;
  }
}
