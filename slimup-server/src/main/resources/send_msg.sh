#!/bin/bash

export LANG=zh_CN.UTF-8

send_to=$1
sms_body=$2

data="<?xml version='1.0' encoding='utf-8'?> \
<soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/' xmlns:soapenc='http://schemas.xmlsoap.org/soap/encoding/' xmlns:tns='http://oap.zte.com.cn:6060/Push/services/SmsRcvService' xmlns:types='http://oap.zte.com.cn:6060/Push/services/SmsRcvService/encodedTypes' xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xmlns:xsd='http://www.w3.org/2001/XMLSchema'> \
  <soap:Body soap:encodingStyle='http://schemas.xmlsoap.org/soap/encoding/'> \
    <q1:receiveSmcMsg xmlns:q1='http://smc.service.push.oap.zte'> \
      <xmlStream xsi:type='xsd:string'>&lt;?xml version='1.0' encoding='utf-8'?&gt;&lt;service&gt;&lt;arguments operate='SendPushSMS' entityName='PushSMS'&gt;&lt;param name='records' type='Dictionary'&gt;&lt;param name='record' type='Dictionary'&gt;&lt;param name='SmcServiceID' type='String'&gt;20357A9230&lt;/param&gt;&lt;param name='UserID' type='String'&gt;10218581&lt;/param&gt;&lt;param name='StaffMoblie' type='String'&gt; $send_to &lt;/param&gt;&lt;param name='PrioRityLevel' type='String'&gt;9&lt;/param&gt;&lt;param name='AppointmentTime' type='String'&gt;20150428094555&lt;/param&gt;&lt;param name='SmsBody' type='String'&gt; $sms_body &lt;/param&gt;&lt;param name='SendSum' type='String'&gt;4&lt;/param&gt;&lt;param name='ExInfo' type='String'&gt;123456789&lt;/param&gt;&lt;param name='BizCode' type='String'&gt;987654321&lt;/param&gt;&lt;/param&gt;&lt;/param&gt;&lt;/arguments&gt;&lt;/service&gt;</xmlStream> \
    </q1:receiveSmcMsg> \
  </soap:Body> \
</soap:Envelope>"
result=`curl --header "POST /Push/services/SmsRcvService HTTP/1.1" --header "Content-Type: text/xml; charset=utf-8" --header "SOAPAction:''" --data "$data" "http://oap.zte.com.cn:6060/Push/services/SmsRcvService"`

