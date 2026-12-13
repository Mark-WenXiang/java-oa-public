console.log(`=======通过短信验证找回密码=======`)
//存放服务器端发送的验证码
let code
//获得项目路径
let ctx = $(`#ctx`).val()

//发送短信验证码
$(`button#sendBtn`).bind(`click`,()=>{
    //获得手机号码
    let phone = $(`#phone`).val()
    //倒计时 60秒
    let time = 60 ;
    //启动定时器
    let timer = setInterval(()=>{
        //设置 按钮为 禁用
        $(`#sendBtn`).prop(`disabled`,true)
        //时间递减
        time--
        //计时器结束
        if (time===0){
            $(`#sendBtn`).prop(`disabled`,false)
            $(`#sendBtn`).text("发送验证码")
            //清除定时器
            return clearInterval(timer)
        }
        //设置显示文本内容
        $(`#sendBtn`).text(time+"S")
    },1000)
    //发送ajax请求
    $.ajax({
        url:`${ctx}/send-sms.do`,
        method:`GET`,
        data:{phone},
        success:res=>{
            code = res.data.code
            console.log(`=====验证码是:${code}===========`)
            alert(res.msg)
        }
    })
})

//验证短信验证码
$(`button#findPswd`).bind(`click`,()=>{
    //发送ajax请求
    let data = {phone:$(`#phone`).val(),code:$(`#code`).val()}
    let url = `${ctx}/validateCode.do`
    $.ajax({
        url,
        data,
        method: `POST`,
        success:res=>{
            if (res.status !==200){
                return alert(res.msg)
            }
            location.href = `${ctx}/register.jsp`
            // /register.html
        }
    })
})