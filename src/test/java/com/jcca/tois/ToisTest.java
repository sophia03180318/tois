package com.jcca.tois;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcca.tois.controller.ToisController;
import com.jcca.tois.service.impl.AuthService;
import com.jcca.tois.service.impl.CallbackRegisterService;
import com.jcca.tois.service.impl.FullAlarmService;
import com.jcca.tois.util.ResultVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @description: 测试
 * @author: sophia
 * @create: 2025/11/20 09:42
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ToisTest {
    @Resource
    private AuthService authService;
    @Resource
    private CallbackRegisterService callbackRegisterService;
    @Resource
    private FullAlarmService fullAlarmService;
    @Resource
    private ToisController toisController;
    @Test
    public void testToken() {
        String token = authService.getToken();
    }

    @Test
    public void testCallbackRegister() {
        ResultVo resultVo = callbackRegisterService.registerCallbackUrl();
        System.out.println(resultVo.getMsg());

    }

    @Test
    public void testAllAlarm() {
        ResultVo resultVo = fullAlarmService.getAllAlarms();
        System.out.println(resultVo.getMsg());

    }


    @Test
    public void testAlarm() throws JsonProcessingException {
        String rep="{\"PlantID\":\"plantXXX\",\"Data\":\"8b035bee60d6da426c3ff458cd48567eb681c1878bd23fb2962d8a888ffd236c102cb7dc76fc1543069b46f545324f0c5bf781a3114a2a9884d83f98175f3b185cbfc4e8469e1392e9df3f99d5ad4174b80bada095bc43c05db9447b4a3e2e863a4fe50f768f9a765b3e642f1d884cb03b7a187be2322b589f63dc2e407e7c92160932ee99740049b6f4503d553c89ff1510c8caaf0aed612b47a2fc5ab92cbbfea79e6b4d8453fa5fad0c7b2fb40386c16be58707a2c40b78f21eacd46f484985b9d2185d8bc72c27adbb017b6c505aeda872c76c92c48bcbb4a0cf818c4654853e3c5d9a552b9646ebb5d4219989c7739e0b78f4065063ad4db746cff65cb94be1e9ea48e016ffbbee25649ba672189e57d11c90bd10b421f3fa041152e8f436a04031772712197e32c9913d48b321110a60cf22f6fe68c19ecfe1ac7f3d5e073c2614690e4143a25e2a7b24bd3629bd94e1fd6ed85980dcddb03c99dbfd36b991639d029a3d5d8997794915cd5668e00aa13f6b64dfc0b69c1edd4ebae53e3e4fb62d3e132601ade03af94eadede49ead8259cdbce0fe077470f81be176bafeec0c7f3afc63f8c6a8d993c9c246b27094f606dc11e0d48337c8c253b4b069dc42a381270d200d2dfd12723e818771fbe185ab60c57be6ef1a1f16078af794890fb92ccb3c66e884230887a8368bd23b2b2adc97c6821e508106360eb90bba5810a469eeb1a835a0e91ad7b9f966021af7e4b603bbe09f5401fa8893aa4c10e1dcada182e2f64d750722443caa439f42951edebf0b7583f0fade7a5cad2d996e277d72823dd7cb2533e1d9379ce98706b3136d9373896dd111da309871bf427ac87a60af3ffb610a75a6e8faac650004bc5401222f377e28787b5b59beceeebdba7f542a0249fd1dda2a6eb5828eb86fdf5abd237355d358a63f252d7372900ca1c0fa3ed84e7bd7ac6148b1658f8239619a614387724e31daeb90deffe7eff3fe2e8e4d131195239846b2f27d1d71e8b4dc3017216c820d8cc3b2e5867159cdaed718bb63350bba1ba23e4d8d17d61670e61c9b0d0d5198d376412fafd3c1078f547acad35ca7233923cc452177073e9e5735385f06da189f53687468c294a62d6513210ed88e12bfac108efe6d63a0471f3937a8d6d7107e82a7c93772dcf9b93cc1784332be91dc2b4527922b22c856e32d72086c8bafd64db0af43f17cf893cb39e248cb7253c5592f2de6f11a9faffd0ad59753c8369ff7fb254e849c10a14e5df4143439d9c309ef7219004a\",\"TimeStamp\":\"20251117144210\",\"Sig\":\"83a564221f69af91ffc52e30008e55b0\"}";
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> reqMap = mapper.readValue(rep, Map.class);
        Map<String, Object> map = toisController.receiveAlarm(reqMap);
        System.out.println(map);
    }

}