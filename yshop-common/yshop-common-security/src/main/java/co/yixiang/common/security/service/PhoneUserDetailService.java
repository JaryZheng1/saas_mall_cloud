package co.yixiang.common.security.service;

import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.mall.common.feign.RemoteMemberUserService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.upms.common.system.dto.UserDto;
import co.yixiang.upms.common.system.vo.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by hupeng on 2020/9/25.
 */
@Slf4j
@Service
public class PhoneUserDetailService extends BaseUserDetailService {


    @Autowired
    private RemoteMemberUserService remoteMemberUserService;

    @Override
    protected UserInfo getUser(String phone) {
        // 手机验证码调用FeignClient根据电话号码查询用户
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.getUserInfo(phone);
        if (yxUserApiResult.getStatus() != 200) {
            throw new YshopException(yxUserApiResult.getMsg());
        }
        UserInfo myUserInfo = new UserInfo();
        myUserInfo.setPermissions(null);
        YxUser yxUser = yxUserApiResult.getData();

        UserDto userDto = new UserDto();
        userDto.setId(yxUser.getUid());
        userDto.setUsername(yxUser.getUsername());
        userDto.setNickName(yxUser.getNickname());
        userDto.setSex("");
        userDto.setPassword(yxUser.getPassword());
        userDto.setAvatar(yxUser.getAvatar());
        userDto.setEmail("");
        userDto.setPhone(yxUser.getPhone());
        userDto.setEnabled(true);

        myUserInfo.setUserDto(userDto);

        log.info("手机端找到该用户，用户名：{}", myUserInfo.getUserDto().getUsername());
        System.out.println("myUserInfo:"+myUserInfo);

        return myUserInfo;
    }
}
