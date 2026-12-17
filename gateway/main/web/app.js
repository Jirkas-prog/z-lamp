'use strict';
const t = ZLampLanguage.text;
const $ = id => document.getElementById(id);
const defaults = {on:false,level:127,kelvin:2700,hue:0,saturation:0};
const fields = ['level','kelvin','hue','saturation'];
let savedNetworks = [], irNames = [];
let state = null, selected = 'all', groupId = null, toastTimer, settingsLoaded = false;
let deviceId=null, wheelPointer=null, sending=false, sendTimer;
let sceneData=null,sceneEditId=null,sceneHues=[240,320],sceneMembers=[];
const pendingControls=new Map();
const errors = {coordinator_offline:t("w221"),coordinator_rejected_or_timeout:t("w222"),invalid_settings:t("w223"),invalid_name:t("w224"),invalid_group:t("w225"),group_limit:t("w226"),empty_group:t("w227"),unknown_target:t("w228"),unknown_light:t("w229")};
async function api(path, body) {
  const response = await fetch('/api/'+path,{method:body===undefined?'GET':'POST',headers:body===undefined?{}:{'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body),signal:AbortSignal.timeout(8000)});
  const data = await response.json();
  if (!response.ok) throw new Error(data.error==='invalid_alias'?t("w230"):errors[data.error] || data.error || t("w231"));
  return data;
}
function toast(message, bad=false) { clearTimeout(toastTimer); $('toast').textContent=message; $('toast').classList.toggle('error',bad); $('toast').hidden=false; toastTimer=setTimeout(()=>{$('toast').hidden=true;},5000); }
async function action(button, job) { if (button) button.disabled=true; try { await job(); } catch(e) { toast(e.message,true); } finally { if(button)button.disabled=false; } }
function node(tag, text, className) { const el=document.createElement(tag); if(text!==undefined)el.textContent=text; if(className)el.className=className; return el; }
function targetOptions() { return [{id:'all',name:t("w021")},...(state?.groups||[]),...(state?.lights||[])]; }
function fillTargets(element, value) { element.replaceChildren(...targetOptions().map(t=>{const o=node('option',t.name);o.value=t.id;return o;})); if(element.id==='irTarget'){const custom=node('option',t("w232"));custom.value='remote';element.prepend(custom);}element.value=value; if(!element.value)element.value='all'; }
function lightName(id) { return state.lights.find(l=>l.id===id)?.name || id; }
function showTab(tab) { ['lights','groups','scenes','remote','settings','updates'].forEach(t=>{$('tab-'+t).hidden=t!==tab;}); document.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('active',b.dataset.tab===tab)); if((tab==='settings'||tab==='remote')&&!settingsLoaded)action(null,loadSettings);if(tab==='scenes'&&!sceneData)action(null,loadScenes);if(tab==='updates')action(null,refreshUpdate);if(tab==='settings')action(null,refreshBle); }
Object.assign(errors,{coordinator_update_required:t("w233"),device_command_failed:t("w234"),leave_timeout:t("w235"),leave_rejected:t("w236")});
function labels() {
  const level=Number($('level').value)*100/254,h=Number($('hue').value),s=Number($('saturation').value);
  $('level-value').textContent=Math.round(level)+' %';$('kelvin-value').textContent=$('kelvin').value+' K';$('hue-value').textContent=h+'°';$('saturation-value').textContent=s+' %';
  $('level').style.background=`linear-gradient(90deg,#dfecac ${level}%,#39433c ${level}%)`;
  $('saturation').style.background=`linear-gradient(90deg,${whiteColor()},hsl(${h} 100% 50%))`;
  const angle=h*Math.PI/180;
  $('color-cursor').style.left=(50+Math.sin(angle)*s*.46)+'%';$('color-cursor').style.top=(50-Math.cos(angle)*s*.46)+'%';
  $('white-mode').classList.toggle('active',s===0);$('full-color').classList.toggle('active',s===100);
  drawWheel();
}
function whiteRgb() {
  const t=Number($('kelvin').value)/100;
  return [255,Math.min(255,Math.max(0,99.4708*Math.log(t)-161.1196)),t<=19?0:Math.min(255,Math.max(0,138.5177*Math.log(t-10)-305.0448))];
}
function whiteColor() { return `rgb(${whiteRgb().map(Math.round).join(' ')})`; }
let wheelTemperature;
function drawWheel() {
  if(wheelTemperature===$('kelvin').value)return;wheelTemperature=$('kelvin').value;
  const canvas=$('color-wheel').querySelector('canvas'),ctx=canvas.getContext('2d'),size=canvas.width,im=ctx.createImageData(size,size),w=whiteRgb();
  for(let y=0;y<size;y++)for(let x=0;x<size;x++) {
    const dx=x-size/2,dy=y-size/2,r=Math.hypot(dx,dy)/(size*.46);if(r>1)continue;
    const h=((Math.atan2(dx,-dy)/(Math.PI*2)+1)%1)*6,f=h-Math.floor(h);
    const rgb=[[1,f,0],[1-f,1,0],[0,1,f],[0,1-f,1],[f,0,1],[1,0,1-f]][Math.floor(h)%6],i=(y*size+x)*4;
    for(let c=0;c<3;c++)im.data[i+c]=(1-r)*w[c]+r*rgb[c]*255;
    im.data[i+3]=255;
  }
  ctx.putImageData(im,0,0);
}
function selectTarget(id) {
  selected=id; fillTargets($('target'),id); selected=$('target').value;
  const light=state.lights.find(l=>l.id===selected); const values=light?.wanted||defaults;
  fields.forEach(f=>{$(f).value=values[f];}); labels();
  $('editor-name').textContent=targetOptions().find(t=>t.id===selected)?.name||selected;
  $('rename').hidden=!light;
  const lo=Math.max(2000,light?.minKelvin||2000),hi=Math.min(6500,light?.maxKelvin||6500);
  $('kelvin').min=lo;$('kelvin').max=Math.max(lo,hi);$('kelvin').step=1;
  if(light?.wanted)$('kelvin').value=light.wanted.kelvin;
  labels();
  $('selection-note').textContent=selected==='display'?t("w237"):light?t("w238"):t("w239");
  renderLights();
}
function renderLights() {
  const list=$('light-list'); list.replaceChildren();
  state.lights.forEach(l=>{
    const b=node('button',undefined,'light-card'+(selected===l.id?' selected':'')); b.type='button'; b.addEventListener('click',()=>selectTarget(l.id));
    const swatch=node('span',undefined,'swatch'); swatch.style.background=l.colorKnown&&l.reported&&l.on?l.color:'#333b49';
    const title=node('span');title.append(node('strong',l.name),node('small',l.id==='display'?(state.display.awake?t("w240"):t("w241")):(l.online?t("w242")+l.id:t("w243")+l.id)));
    const status=l.removing?t("w244"):l.removeError?t("w245"):!l.online?t("w246"):!l.reported?t("w247"):l.id==='display'&&!state.display.awake?t("w248"):l.id==='display'&&state.display.mode==='status'?t("w249"):l.on?t("w250")+Math.round(l.level*100/254)+' %':t("w251");
    b.append(swatch,title,node('span',status,'state'));
    const row=node('div',undefined,'device-card-row'),settings=node('button','⚙','device-settings');settings.type='button';settings.setAttribute('aria-label',t("w252")+l.name);
    settings.addEventListener('click',()=>{selectTarget(l.id);openDevice(l.id);});row.append(b,settings);list.append(row);
  });
}
function renderGroups() {
  $('group-list').replaceChildren();
  if(!state.groups.length)$('group-list').append(node('p',t("w253"),'muted'));
  state.groups.forEach(g=>{
    const card=node('section',undefined,'panel group-card');card.append(node('h2',g.name),node('p',g.members.map(lightName).join(' · ')));
    const actions=node('div',undefined,'actions'),control=node('button',t("w254"),'primary'),edit=node('button',t("edit"));
    control.addEventListener('click',()=>{showTab('lights');selectTarget(g.id);});edit.addEventListener('click',()=>editGroup(g));actions.append(control,edit);card.append(actions);$('group-list').append(card);
  });
}
function render() {
  $('device-name').textContent=state.alias;document.title=state.alias+t("w255");
  $('alias-status').textContent=t("w256",state.alias,state.hostname,state.aliasPending?t("w257"):'');
  const physical=state.lights.filter(l=>l.id!=='display'),lit=physical.filter(l=>l.online&&l.reported&&l.on).length,unknown=physical.filter(l=>!l.online||!l.reported).length;
  $('connection').textContent=state.connected?t("w258"):t("w259");
  $('summary').textContent=t("w260",lit,physical.length,unknown?' · '+unknown+t("w261"):'');
  $('empty').hidden=physical.length!==0;
  $('pair-title').textContent=state.joinSeconds>0?t("w262",state.joinSeconds):t("w263");
  if(state.joinSeconds>0)$('pairing').hidden=false;
  $('pair-start').disabled=!state.connected||state.joinSeconds>0;$('pair-stop').disabled=!state.connected||state.joinSeconds===0;
  const available=targetOptions(); if(!available.some(t=>t.id===selected))selectTarget('all');
  fillTargets($('target'),selected); const presetTarget=$('presetTarget').value;fillTargets($('presetTarget'),presetTarget); const irTarget=$('irTarget').value;fillTargets($('irTarget'),irTarget);
  $('editor-name').textContent=available.find(t=>t.id===selected)?.name||selected;
  renderLights();renderGroups();renderIrStatus();renderTimers();
  renderDeviceStatus();
  $('network-summary').textContent=state.apActive?t("w264",state.apSsid,state.apIp):state.staConnected?`Wi‑Fi: ${state.staSsid} · ${state.staIp}`:t("w265",state.networkCount?t("w266"):t("w267"));
  $('ap-status').textContent=state.apEnabled?(state.apActive?t("w268"):t("w269")):t("w270");
  $('diagnostics').textContent=t("w271",state.connected?t("w272")+state.channel:t("w273"),state.clients,state.lastError?t("w274")+state.lastError:'',state.wifiError?' Wi‑Fi: '+state.wifiError:'');
}
async function refresh() { const first=state===null;state=await api('state');render();if(first){selectTarget('all');openBluetoothLink();}$('workspace').inert=false; }
async function poll() { try {await refresh();}catch(e){$('connection').textContent=t("w275");if(!state)$('summary').textContent=t("w276");}finally{setTimeout(poll,2000);} }
function queueChange(patch) {
  pendingControls.set(selected,{...pendingControls.get(selected),...patch});
  $('control-status').textContent=t("w277");
  if(!sending && !sendTimer)sendTimer=setTimeout(sendChanges,140);
}
async function sendChanges() {
  sendTimer=null;if(sending || !pendingControls.size)return;sending=true;
  const [target,patch]=pendingControls.entries().next().value;pendingControls.delete(target);
  try {await api('control',{target,patch});$('control-status').textContent=t("w278");}
  catch(e){toast(e.message,true);$('control-status').textContent=t("w279");}
  finally {sending=false;if(pendingControls.size)sendTimer=setTimeout(sendChanges,140);else action(null,refresh);}
}
async function change(patch) { queueChange(patch); }
async function flushControls() {
  clearTimeout(sendTimer);sendTimer=null;
  while(sending || pendingControls.size) {
    if(!sending)await sendChanges();else await new Promise(resolve=>setTimeout(resolve,30));
  }
}
function wheelMove(e) {
  const box=$('color-wheel').getBoundingClientRect(),dx=e.clientX-box.left-box.width/2,dy=e.clientY-box.top-box.height/2;
  const saturation=Math.min(100,Math.round(Math.hypot(dx,dy)/(box.width*.46)*100));
  if(saturation>0)$('hue').value=Math.round((Math.atan2(dx,-dy)*180/Math.PI+360)%360);
  $('saturation').value=saturation;labels();queueChange({hue:Number($('hue').value),saturation});
}
$('color-wheel').addEventListener('pointerdown',e=>{if(wheelPointer!==null || e.button!==0)return;wheelPointer=e.pointerId;$('color-wheel').setPointerCapture(e.pointerId);wheelMove(e);});
$('color-wheel').addEventListener('pointermove',e=>{if(e.pointerId===wheelPointer)wheelMove(e);});
$('color-wheel').addEventListener('pointerup',e=>{if(e.pointerId===wheelPointer){wheelMove(e);wheelPointer=null;}});
$('color-wheel').addEventListener('pointercancel',()=>{wheelPointer=null;});
$('white-mode').addEventListener('click',()=>{$('saturation').value=0;labels();queueChange({saturation:0});});
$('full-color').addEventListener('click',()=>{$('saturation').value=100;labels();queueChange({hue:Number($('hue').value),saturation:100});});
for(const kind of ['wake','power']) {
  for(const [key,title,min,max] of [['level',t("w048"),1,100],['kelvin',t("w049"),2000,6500],['hue',t("w050"),0,360],['saturation',t("w051"),0,100]]) {
    const label=node('label',title),input=node('input');input.id=kind+'-'+key;input.type='number';input.min=min;input.max=max;input.required=true;label.append(input);$(kind+'-values').append(label);
  }
  $(kind+'-mode').addEventListener('change',()=>startupFields(kind));
  $(kind+'-copy').addEventListener('click',()=>fillStartup(kind,state.lights.find(l=>l.id===deviceId)?.wanted||defaults));
  $(kind+'-form').addEventListener('submit',e=>{e.preventDefault();const id=deviceId,mode=Number($(kind+'-mode').value),v={on:true};
    ['level','kelvin','hue','saturation'].forEach(key=>{v[key]=Number($(kind+'-'+key).value);});v.level=Math.max(1,Math.round(v.level*254/100));
    action(e.submitter,async()=>{await api('startup',{id,[kind+'Mode']:mode,[kind]:v});await refresh();toast(kind==='wake'?t("w280"):mode?t("w281"):t("w282"));});
  });
}
function fillStartup(kind,v) {
  ['kelvin','hue','saturation'].forEach(key=>{$(kind+'-'+key).value=v[key];});$(kind+'-level').value=Math.max(1,Math.round(v.level*100/254));
}
function startupFields(kind) {
  const preset=Number($(kind+'-mode').value)===(kind==='wake'?1:4);
  $(kind+'-values').hidden=!preset;$(kind+'-copy').hidden=!preset;
  $(kind+'-values').querySelectorAll('input').forEach(input=>{input.disabled=!preset;});
}
function openDevice(id) {
  const l=state.lights.find(l=>l.id===id);if(!l)return;deviceId=id;
  $('device-title').textContent=l.name;$('device-label').value=l.name;
  const v=l.wanted||defaults;$('device-on').checked=v.on;
  $('device-level').value=Math.max(1,Math.round(v.level*100/254));
  ['kelvin','hue','saturation'].forEach(f=>{$('device-'+f).value=v[f];});
  $('device-kelvin').min=Math.max(2000,l.minKelvin||2000);$('device-kelvin').max=Math.min(6500,l.maxKelvin||6500);
  $('device-kelvin').value=Math.min(Number($('device-kelvin').max),Math.max(Number($('device-kelvin').min),v.kelvin));
  $('device-transition').value=(l.transition??3)/10;$('device-color').value=l.legacyXy?'xy':'native';
  $('device-config-form').hidden=id==='display';$('device-removal').hidden=id==='display';$('device-removal').open=false;
  $('display-device-note').hidden=id!=='display';
  $('device-startup').hidden=id==='display';
  for(const kind of ['wake','power']) { $(kind+'-mode').value=l.startup?.[kind+'Mode']||0;fillStartup(kind,l.startup?.[kind]||{...defaults,on:true});startupFields(kind); }
  renderDeviceStatus();$('device-dialog').showModal();
}
function renderDeviceStatus() {
  if(!deviceId)return;const l=state.lights.find(l=>l.id===deviceId);
  if(!l){$('device-dialog').close();deviceId=null;settingsLoaded=false;toast(t("w283"));return;}
  $('device-info').textContent=l.id==='display'?t("w284"):`${l.manufacturer||t("w285")} · ${l.model||t("w286")} · IEEE ${l.id}`;
  $('device-status').textContent=l.removing?t("w287"):l.removeError?(errors[l.removeError]||l.removeError):l.online?t("w288"):t("w289");
  const supported=state.deviceApi>=1 && state.connected;
  ['remove-device','identify'].forEach(id=>{$(id).disabled=!supported||l.removing||!l.online;});
  $('force-remove').disabled=!supported;
  $('device-config-form').querySelector('button').disabled=!supported||l.removing;
  if(l.id!=='display' && !state.deviceApi)$('device-status').textContent=errors.coordinator_update_required;
  const startSupported=supported && state.deviceApi>=3 && !l.removing;
  $('wake-form').querySelector('.primary').disabled=!startSupported;
  $('power-form').querySelector('.primary').disabled=!startSupported || !l.online || l.powerStatus===1;
  const powerStates=[t("w290"),t("w291"),t("w292"),t("w293"),t("w294")];
  $('power-status').textContent=!startSupported?errors.coordinator_update_required:(powerStates[l.powerStatus||0]+(l.powerError?' '+(errors[l.powerError]||l.powerError):''));
}
$('device-close').addEventListener('click',()=>$('device-dialog').close());
$('device-dialog').addEventListener('close',()=>{deviceId=null;});
$('display-settings').addEventListener('click',()=>{$('device-dialog').close();showTab('settings');$('screen-form').scrollIntoView({behavior:'smooth'});});
$('device-name-form').addEventListener('submit',e=>{e.preventDefault();const id=deviceId;action(e.submitter,async()=>{await api('rename',{id,name:$('device-label').value.trim()});await refresh();$('device-title').textContent=lightName(id);toast(t("w295"));});});
$('device-values-form').addEventListener('submit',e=>{e.preventDefault();const target=deviceId;const patch={on:$('device-on').checked,level:Math.max(1,Math.round(Number($('device-level').value)*254/100))};['kelvin','hue','saturation'].forEach(f=>{patch[f]=Number($('device-'+f).value);});action(e.submitter,async()=>{await flushControls();await api('control',{target,patch});await refresh();if(selected===target){fields.forEach(f=>{$(f).value=patch[f];});labels();}toast(t("w296"));});});
$('device-config-form').addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{await api('device',{id:deviceId,transition:Math.round(Number($('device-transition').value)*10),legacyXy:$('device-color').value==='xy'});toast(t("w297"));await refresh();});});
$('identify').addEventListener('click',()=>action($('identify'),async()=>{await api('identify',{id:deviceId});toast(t("w298"));}));
for(const [button,force] of [['remove-device',false],['force-remove',true]])$(button).addEventListener('click',()=>{
  const id=deviceId,name=lightName(id),message=force?t("w299",name):t("w300",name);
  if(confirm(message))action($(button),async()=>{await flushControls();await api('remove',{id,force});settingsLoaded=false;toast(force?t("w301"):t("w302"));await refresh();});
});
async function loadSettings() {
  const settings=await api('settings');
  ['bootOn','irEnabled'].forEach(k=>{$(k).checked=settings[k];});
  ['alias','timeout','statusBrightness','mode','apSsid','apPassword'].forEach(k=>{$(k).value=settings[k];});
  $('displayLanguage').value=settings.displayLanguage || 'cs';
  fillTargets($('presetTarget'),settings.presetTarget); fillTargets($('irTarget'),settings.irTarget);
  irNames=settings.irKeys.map((name,i)=>ZLampLanguage.language==='en' && i<2?['Brightness +','Brightness −'][i]:name);renderIrKeys();
  $('presetLevel').value=Math.round(settings.preset.level*100/254);
  ['Kelvin','Hue','Saturation'].forEach(k=>{$('preset'+k).value=settings.preset[k.toLowerCase()];});
  savedNetworks=settings.networks.map(n=>({...n}));renderNetworks();settingsLoaded=true;
  await loadScenes();
}
function renderIrStatus() {
  const ir=state?.ir;if(!ir)return;
  $('ir-status').textContent=ir.learningKey>=0?t("w303",irNames[ir.learningKey]||t("w304"),ir.learningSeconds):ir.sceneName?t("w305",ir.sceneName,Math.round(ir.sceneLevel*100/254)):t("w306");
  $('scene-running').textContent=ir.sceneName?t("w307",ir.sceneName,Math.round(ir.sceneLevel*100/254)):t("w100");$('scene-stop').disabled=!ir.sceneName;
  $('ir-last').textContent=ir.lastCode?t("w308",ir.lastCode,irNames[ir.lastKey]||t("w309"),Math.floor(ir.age)):t("w310");
  $('ir-cancel').disabled=ir.learningKey<0;
  document.querySelectorAll('#ir-keys button').forEach((button,i)=>{
    button.classList.toggle('active',i===ir.learningKey);button.querySelector('small').textContent=ir.codes[i]||t("w311");
  });
}
function renderIrKeys() {
  $('ir-keys').replaceChildren(...irNames.map((name,key)=>{
    const button=node('button');button.type='button';button.setAttribute('aria-label',t("w312")+name);
    button.append(node('span',name),node('small',''));button.addEventListener('click',()=>action(button,async()=>{await api('ir/learn',{key});await refresh();}));return button;
  }));renderIrStatus();
}
$('ir-cancel').addEventListener('click',()=>action($('ir-cancel'),async()=>{await api('ir/cancel',{});await refresh();}));
$('ir-reset').addEventListener('click',()=>{if(confirm(t("w313")))action($('ir-reset'),async()=>{await api('ir/reset',{});await refresh();});});
function editGroup(group) {
  groupId=group?.id||null;$('group-name').value=group?.name||'';$('group-heading').textContent=group?t("edit_group"):t("w090");$('delete-group').hidden=!group;
  $('group-members').replaceChildren();state.lights.forEach(l=>{const label=node('label',undefined,'check'),box=document.createElement('input');box.type='checkbox';box.value=l.id;box.checked=group?.members.includes(l.id)||false;label.append(box,document.createTextNode(l.name));$('group-members').append(label);});$('group-form').hidden=false;$('group-name').focus();
}
document.querySelectorAll('[data-tab]').forEach(b=>b.addEventListener('click',()=>showTab(b.dataset.tab)));
$('target').addEventListener('change',()=>selectTarget($('target').value));
fields.forEach(f=>{for(const event of ['input','change'])$(f).addEventListener(event,()=>{labels();queueChange({[f]:Number($(f).value)});});});
$('power-on').addEventListener('click',()=>action($('power-on'),()=>change({on:true})));$('power-off').addEventListener('click',()=>action($('power-off'),()=>change({on:false})));
$('pair-open').addEventListener('click',()=>{$('pairing').hidden=!$('pairing').hidden;});
$('pair-start').addEventListener('click',()=>action($('pair-start'),async()=>{await api('pair',{seconds:180});toast(t("w314"));await refresh();}));
$('pair-stop').addEventListener('click',()=>action($('pair-stop'),async()=>{await api('pair',{seconds:0});await refresh();}));
$('rename').addEventListener('click',()=>openDevice(selected));
$('new-group').addEventListener('click',()=>editGroup(null));$('cancel-group').addEventListener('click',()=>{$('group-form').hidden=true;});
$('group-form').addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{
  const members=[...$('group-members').querySelectorAll('input:checked')].map(box=>box.value);
  await api('group',{...(groupId?{id:groupId}:{}),name:$('group-name').value,members});$('group-form').hidden=true;toast(t("w315"));await refresh();settingsLoaded=false;
});});
$('delete-group').addEventListener('click',()=>{if(confirm(t("w316")))action($('delete-group'),async()=>{await api('group',{id:groupId,delete:true});$('group-form').hidden=true;settingsLoaded=false;await refresh();});});
function settingsForm(id, values, message) { $(id).addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{await api('settings',values());toast(message);await refresh();});}); }
$('irTarget').addEventListener('change',()=>{$('ir-members-box').hidden=$('irTarget').value!=='remote';});
$('ir-form').addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{
  const members=[...$('ir-members').querySelectorAll('input:checked')].map(b=>b.value);
  if($('irTarget').value==='remote' && !members.length)throw new Error(t("w317"));
  await api('remote',{irMembers:members});await api('settings',{irEnabled:$('irEnabled').checked,irTarget:$('irTarget').value});toast(t("w318"));await refresh();
});});
settingsForm('alias-form',()=>({alias:$('alias').value}),t("w319"));
settingsForm('screen-form',()=>({displayLanguage:$('displayLanguage').value,bootOn:$('bootOn').checked,timeout:Number($('timeout').value),statusBrightness:Number($('statusBrightness').value),mode:$('mode').value}),t("w320"));
settingsForm('wifi-form',()=>({apSsid:$('apSsid').value,apPassword:$('apPassword').value}),t("w321"));
settingsForm('networks-form',()=>({networks:savedNetworks}),t("w322"));
settingsForm('preset-form',()=>({presetTarget:$('presetTarget').value,preset:{on:true,level:Math.max(1,Math.round(Number($('presetLevel').value)*254/100)),kelvin:Number($('presetKelvin').value),hue:Number($('presetHue').value),saturation:Number($('presetSaturation').value)}}),t("w323"));
function renderNetworks() {
  $('network-list').replaceChildren();
  savedNetworks.forEach((network,i)=>{
    const box=node('fieldset');box.append(node('legend',t("w324",i+1)));
    for(const [key,title] of [['ssid',t("w325")],['password',t("w326")]]) {
      const label=node('label',title),input=node('input');input.value=network[key];input.required=true;input.autocomplete='off';input.dataset.field=key;
      input.type=key==='password'?'password':'text';input.maxLength=key==='ssid'?32:63;if(key==='password')input.minLength=8;
      input.addEventListener('input',()=>{network[key]=input.value;});label.append(input);box.append(label);
    }
    const actions=node('div',undefined,'actions');
    for(const [title,delta] of [[t("w327"),-1],[t("w328"),1],[t("w329"),0]]) {
      const button=node('button',title);button.type='button';button.disabled=delta<0?i===0:delta>0?i===savedNetworks.length-1:false;
      button.addEventListener('click',()=>{if(delta)[savedNetworks[i],savedNetworks[i+delta]]=[savedNetworks[i+delta],savedNetworks[i]];else savedNetworks.splice(i,1);renderNetworks();});actions.append(button);
    }
    box.append(actions);$('network-list').append(box);
  });
  $('add-network').disabled=savedNetworks.length>=5;
}
$('add-network').addEventListener('click',()=>{if(savedNetworks.length<5){savedNetworks.push({ssid:'',password:''});renderNetworks();}});
$('reboot').addEventListener('click',()=>{if(confirm(t("w330")))action($('reboot'),async()=>{await api('reboot',{});toast(t("w331"));});});
Object.assign(errors,{invalid_remote:t("w332"),invalid_scene:t("w333"),empty_scene:t("w334"),unknown_scene:t("w335"),scene_missing_device:t("w336"),scene_limit:t("w337")});
Object.assign(errors,{scene_changed:t("w338"),invalid_startup:t("w339"),startup_info_missing:t("w340"),startup_color_unsupported:t("w341"),startup_busy:t("w342"),startup_attribute_unsupported:t("w343"),startup_write_rejected:t("w344"),startup_readback_mismatch:t("w345"),startup_readback_invalid:t("w346"),startup_timeout:t("w347")});
function hueHex(h) {
  const f=h/60%1,rgb=[[1,f,0],[1-f,1,0],[0,1,f],[0,1-f,1],[f,0,1],[1,0,1-f]][Math.floor(h/60)%6];
  return '#'+rgb.map(v=>Math.round(v*255).toString(16).padStart(2,'0')).join('');
}
function hexHue(hex) {
  const [r,g,b]=[1,3,5].map(i=>parseInt(hex.slice(i,i+2),16)/255),hi=Math.max(r,g,b),lo=Math.min(r,g,b),d=hi-lo;
  if(d<.03)return null;
  const h=hi===r?(g-b)/d:hi===g?2+(b-r)/d:4+(r-g)/d;return (Math.round(h*60)+360)%360;
}
function recommendedScale(count) {
  if(count===10)return [1,2,4,7,12,20,32,50,75,100];
  let previous=0;return Array.from({length:count},(_,i)=>{previous=Math.min(100-(count-1-i),Math.max(previous+1,Math.round(100**(i/(count-1)))));return previous;});
}
function brightnessValues() {return [...$('brightness-levels').querySelectorAll('input')].map(input=>Number(input.value));}
function brightnessScale(reset=true) {
  const count=Math.min(32,Math.max(2,Math.floor(Number($('brightness-steps').value)||10))),custom=$('brightness-mode').value==='custom';
  if(reset) {
    const values=recommendedScale(count);$('brightness-levels').replaceChildren(...values.map((v,i)=>{const label=node('label',`Krok ${i+1} (%)`),input=node('input');input.type='number';input.min=1;input.max=100;input.required=true;input.value=v;input.addEventListener('input',()=>brightnessScale(false));label.append(input);return label;}));
  }
  $('brightness-levels').hidden=!custom;$('brightness-levels').querySelectorAll('input').forEach(i=>{i.disabled=!custom;});
  const values=custom?brightnessValues():recommendedScale(count);$('brightness-scale').textContent=values.map(v=>v+' %').join(' → ');
}
async function loadScenes() {
  sceneData=await api('scenes');
  if(ZLampLanguage.language==='en')sceneData.modes=sceneData.modes.map((mode,i)=>({...mode,name:ZLampModesEn[i]?.[0]||mode.name,description:ZLampModesEn[i]?.[1]||mode.description}));
  renderSceneList();renderRemote();
}
function renderRemote() {
  $('white-kelvin').value=sceneData.whiteKelvin;$('white-level').value=Math.max(1,Math.round(sceneData.whiteLevel*100/254));
  $('brightness-steps').value=sceneData.brightnessSteps;$('brightness-mode').value=sceneData.customBrightness?'custom':'auto';brightnessScale();
  if(sceneData.customBrightness){[...$('brightness-levels').querySelectorAll('input')].forEach((input,i)=>{input.value=sceneData.brightnessLevels[i];});brightnessScale(false);}
  $('ir-members').replaceChildren(...state.lights.map(l=>{const label=node('label',undefined,'check'),box=node('input');box.type='checkbox';box.value=l.id;box.checked=sceneData.irMembers?.includes(l.id)||false;label.append(box,document.createTextNode(l.name));return label;}));$('ir-members-box').hidden=$('irTarget').value!=='remote';
  $('remote-buttons').replaceChildren(...['FLASH','STROBE','FADE / MODE','SMOOTH'].map((name,i)=>{
    const label=node('label',name),select=node('select');select.id='remote-button-'+i;
    const off=node('option',t("no_action"));off.value='';select.append(off);
    sceneData.scenes.forEach(s=>{const option=node('option',s.name);option.value=s.id;select.append(option);});select.value=sceneData.buttons[i]||'';label.append(select);return label;
  }));
}
function renderSceneList() {
  $('scene-list').replaceChildren(...sceneData.scenes.map(s=>{
    const card=node('section',undefined,'panel scene-card');card.append(node('h2',s.name),node('p',sceneData.modes[s.mode].description));
    card.append(node('p',t("w348",Math.round(s.level*100/254),s.hold/10,s.fade/10),'hint'));
    card.append(node('p',s.useIr?t("w349"):s.members.map(m=>lightName(m[0])).join(' · ')||t("w350"),'hint'));
    const actions=node('div',undefined,'actions'),run=node('button',t("run"),'primary'),edit=node('button',t("w351"));
    run.addEventListener('click',()=>action(run,async()=>{await flushControls();await api('scene/run',{id:s.id});await refresh();}));
    edit.addEventListener('click',()=>editScene(s));actions.append(run,edit);card.append(actions);return card;
  }));$('new-scene').disabled=sceneData.scenes.length>=8;
}
function editScene(s) {
  sceneEditId=s?.id||null;$('scene-heading').textContent=s?t("w351"):t("w102");$('scene-name').value=s?.name||'';
  $('scene-mode').replaceChildren(...sceneData.modes.map((mode,i)=>{const o=node('option',mode.name);o.value=i;return o;}));
  $('scene-mode').value=s?.mode??0;$('scene-level').value=Math.max(1,Math.round((s?.level??127)*100/254));
  $('scene-hold').value=(s?.hold??0)/10;$('scene-fade').value=(s?.fade??20)/10;
  $('scene-scope').value=s?.useIr===false?'members':'ir';$('scene-stagger').checked=s?.stagger||false;
  sceneHues=[...(s?.hues||[240,320])];sceneMembers=(s?.members||[]).map(m=>[...m]);
  $('scene-delete').hidden=!s;$('scene-form').hidden=false;sceneMode();sceneScope();renderPalette();renderSceneMembers();$('scene-name').focus();
}
function sceneMode() {
  const mode=Number($('scene-mode').value);$('scene-description').textContent=sceneData.modes[mode].description;$('scene-palette-box').hidden=mode!==12;
}
function sceneScope() { const explicit=$('scene-scope').value==='members';$('scene-members-box').hidden=!explicit;$('scene-stagger-label').hidden=explicit; }
function renderPalette() {
  $('scene-palette').replaceChildren(...sceneHues.map((h,i)=>{
    const row=node('div',undefined,'palette-row'),label=node('label',t("w352",i+1)),picker=node('input');picker.type='color';picker.value=hueHex(h);picker.setAttribute('aria-label',t("w352",i+1));
    picker.addEventListener('change',()=>{const hue=hexHue(picker.value);if(hue===null){toast(t("w353"),true);picker.value=hueHex(sceneHues[i]);return;}sceneHues[i]=hue;picker.value=hueHex(hue);});label.append(picker);row.append(label);
    for(const [text,delta] of [['↑',-1],['↓',1],[t("w329"),0]]) {
      const b=node('button',text);b.type='button';b.setAttribute('aria-label',`${text} barvu ${i+1}`);b.disabled=delta<0?i===0:delta>0?i===sceneHues.length-1:sceneHues.length<=2;
      b.addEventListener('click',()=>{if(delta)[sceneHues[i],sceneHues[i+delta]]=[sceneHues[i+delta],sceneHues[i]];else sceneHues.splice(i,1);renderPalette();});row.append(b);
    }
    return row;
  }));$('scene-add-color').disabled=sceneHues.length>=8;
}
function renderSceneMembers() {
  const available=state.lights.filter(l=>!sceneMembers.some(m=>m[0]===l.id));
  $('scene-add-member').replaceChildren(...available.map(l=>{const o=node('option',l.name);o.value=l.id;return o;}));$('scene-add-light').disabled=!available.length;
  $('scene-members').replaceChildren(...sceneMembers.map((m,i)=>{
    const row=node('div',undefined,'scene-member'),label=node('label',`${i+1}. ${lightName(m[0])}`),offset=node('input');
    offset.type='number';offset.min=1;offset.max=32;offset.value=m[1]+1;offset.required=true;offset.setAttribute('aria-label',t("w354")+lightName(m[0]));
    offset.addEventListener('input',()=>{m[1]=Number(offset.value)-1;});label.append(node('small',t("w355")),offset);row.append(label);
    const actions=node('div',undefined,'actions');for(const [text,delta] of [['↑',-1],['↓',1],[t("w329"),0]]) {
      const b=node('button',text);b.type='button';b.setAttribute('aria-label',t("w356",text,i+1));b.disabled=delta<0?i===0:delta>0?i===sceneMembers.length-1:false;
      b.addEventListener('click',()=>{if(delta)[sceneMembers[i],sceneMembers[i+delta]]=[sceneMembers[i+delta],sceneMembers[i]];else sceneMembers.splice(i,1);renderSceneMembers();});actions.append(b);
    }row.append(actions);return row;
  }));
}
$('new-scene').addEventListener('click',()=>editScene(null));$('scene-cancel').addEventListener('click',()=>{$('scene-form').hidden=true;});
$('scene-mode').addEventListener('change',()=>{const mode=sceneData.modes[Number($('scene-mode').value)];$('scene-hold').value=mode.hold/10;$('scene-fade').value=mode.fade/10;sceneMode();});
$('scene-scope').addEventListener('change',sceneScope);
$('scene-add-color').addEventListener('click',()=>{if(sceneHues.length<8){sceneHues.push((sceneHues.at(-1)+60)%360);renderPalette();}});
$('scene-add-light').addEventListener('click',()=>{const id=$('scene-add-member').value;if(id && !sceneMembers.some(m=>m[0]===id)){sceneMembers.push([id,sceneMembers.length]);renderSceneMembers();}});
$('scene-all-lights').addEventListener('click',()=>{state.lights.filter(l=>l.id!=='display').forEach(l=>{if(!sceneMembers.some(m=>m[0]===l.id))sceneMembers.push([l.id,sceneMembers.length]);});renderSceneMembers();});
$('scene-same').addEventListener('click',()=>{sceneMembers.forEach(m=>{m[1]=0;});renderSceneMembers();});
$('scene-stagger-all').addEventListener('click',()=>{sceneMembers.forEach((m,i)=>{m[1]=i;});renderSceneMembers();});
$('scene-form').addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{
  const hold=Math.round(Number($('scene-hold').value)*10),fade=Math.round(Number($('scene-fade').value)*10),useIr=$('scene-scope').value==='ir';
  if(hold+fade<5)throw new Error(t("w357"));if(!useIr && !sceneMembers.length)throw new Error(t("w358"));
  await api('scenes',{...(sceneEditId?{id:sceneEditId}:{}),name:$('scene-name').value.trim(),mode:Number($('scene-mode').value),level:Math.max(1,Math.round(Number($('scene-level').value)*254/100)),hold,fade,useIr,stagger:$('scene-stagger').checked,hues:sceneHues,members:useIr?[]:sceneMembers});
  $('scene-form').hidden=true;await loadScenes();await refresh();toast(t("w359"));
});});
$('scene-delete').addEventListener('click',()=>{if(confirm(t("w360")))action($('scene-delete'),async()=>{await api('scenes',{id:sceneEditId,delete:true});$('scene-form').hidden=true;await loadScenes();await refresh();});});
$('scene-stop').addEventListener('click',()=>action($('scene-stop'),async()=>{await api('scene/stop',{});await refresh();}));
$('brightness-steps').addEventListener('change',()=>{if(Number($('brightness-steps').value)!==brightnessValues().length)brightnessScale();});$('brightness-mode').addEventListener('change',()=>brightnessScale(false));
$('remote-form').addEventListener('submit',e=>{e.preventDefault();action(e.submitter,async()=>{
  const levels=brightnessValues();
  if($('brightness-mode').value==='custom' && levels.some((v,i)=>!Number.isInteger(v) || v<1 || v>100 || i>0 && v<=levels[i-1]))throw new Error(t("w361"));
  await api('remote',{whiteKelvin:Number($('white-kelvin').value),whiteLevel:Math.max(1,Math.round(Number($('white-level').value)*254/100)),brightnessSteps:Number($('brightness-steps').value),customBrightness:$('brightness-mode').value==='custom',brightnessLevels:brightnessValues(),buttons:[0,1,2,3].map(i=>$('remote-button-'+i).value||null)});
  await loadScenes();toast(t("w362"));
});});
labels();poll();

const updatePhases={clock:t("w363"),download:t("w364"),transfer:t("w365"),validate:t("w366"),restart:'Deska se restartuje…',verify_boot:t("w367"),done:t("w368"),error:t("w369")};
Object.assign(errors,{update_busy:t("w370"),update_target:t("w371"),update_wrong_board:t("w372"),update_header:t("w373"),update_size:t("w374"),update_https_url:t("w375"),update_https_failed:t("w376"),update_clock:t("w377"),update_cancelled:t("w378"),update_interrupted:t("w379"),update_checksum:t("w380"),update_invalid_image:t("w381"),update_boot_unconfirmed:t("w382"),update_partition:t("w383"),update_boot_failed:t("w384"),update_commit_unknown:t("w385"),update_restarting:t("w386")});
let updateInfo=null,updatePolling=false,updatePending=null;
try{updatePending=JSON.parse(localStorage.getItem('lamp-update')||'null');}catch{}
function rememberUpdate(value){updatePending=value;if(value)localStorage.setItem('lamp-update',JSON.stringify(value));else localStorage.removeItem('lamp-update');}
async function refreshUpdate() {
  if(updatePolling)return;updatePolling=true;
  try {
    const info=await api('update/status');updateInfo=info;
    $('update-versions').textContent=`T‑Display: ${info.gateway.version}${info.gateway.confirmed?'':t("w387")}\nXIAO C6: ${info.coordinator.version||t("w388")}${info.coordinator.available?'':t("w389")}`;
    let message=info.error?(errors[info.error]||info.error):(updatePhases[info.phase]||t("w390"));
    if(updatePending) {
      const target=info[updatePending.target];
      if(info.expectedId && info.target===(updatePending.target==='gateway'?1:2) && (info.busy || info.phase==='done')) {updatePending.id=info.expectedId;rememberUpdate(updatePending);}
      if(target.boot!==updatePending.boot && target.confirmed && updatePending.id && target.id===updatePending.id) {message=t("w391");rememberUpdate(null);}
      else if(info.error && !info.busy)rememberUpdate(null);
      else if(Date.now()-updatePending.started>600000) {message=t("w392");rememberUpdate(null);}
      else if(!info.busy)message=t("w393");
    }
    $('update-phase').textContent=message;$('update-progress').value=info.total?info.received*100/info.total:0;
    $('update-bytes').textContent=info.total?`${Math.round(info.received/1024)} / ${Math.round(info.total/1024)} KiB potvrzeno`:'';
    $('update-cancel').disabled=!info.busy || [t("w216"),'verify_boot','done'].includes(info.phase);
    $('update-form').querySelector('.primary').disabled=info.busy || !!updatePending;
  } catch(e) {if(updatePending)$('update-phase').textContent=t("w394");else $('update-phase').textContent=e.message;}
  finally {updatePolling=false;}
}
$('update-source').addEventListener('change',()=>{const url=$('update-source').value==='url';$('update-file-label').hidden=url;$('update-file').disabled=url;$('update-url-label').hidden=!url;$('update-url').disabled=!url;$('update-url').required=url;});
$('update-cancel').addEventListener('click',async()=>{await action($('update-cancel'),async()=>{await api('update/cancel',{});});await refreshUpdate();});
$('update-form').addEventListener('submit',async e=>{e.preventDefault();await action(e.submitter,async()=>{
  await refreshUpdate();if(!updateInfo || updateInfo.busy)throw new Error(t("w395"));
  const target=$('update-target').value,pending={target,boot:updateInfo[target].boot,id:'',started:Date.now()};
  if(target==='coordinator'&&!updateInfo.coordinator.available)throw new Error(errors.coordinator_update_required);
  if($('update-source').value==='url') {await api('update/url',{target,url:$('update-url').value});rememberUpdate(pending);}
  else {
    const file=$('update-file').files[0];if(!file || file.size<432)throw new Error(errors.update_header);
    const header=new Uint8Array(await file.slice(0,144).arrayBuffer()),view=new DataView(header.buffer);
    if(new TextDecoder().decode(header.slice(0,8))!=='ZLAMPOTA' || header[8]!==1 || view.getUint32(12,true)+144!==file.size)throw new Error(errors.update_header);
    if(header[9]!==({gateway:1,coordinator:2})[target])throw new Error(errors.update_wrong_board);
    pending.id=[...header.slice(112,144)].map(v=>v.toString(16).padStart(2,'0')).join('');rememberUpdate(pending);
    try {
      const response=await fetch('/api/update/'+target,{method:'POST',headers:{'Content-Type':'application/octet-stream'},body:file});
      const result=await response.json();if(!response.ok){rememberUpdate(null);throw new Error(errors[result.error]||result.error);}
    } catch(e) {await refreshUpdate();if(updateInfo?.error)rememberUpdate(null);throw e;}
  }
  await refreshUpdate();
});await refreshUpdate();});
setInterval(()=>{if(!$('tab-updates').hidden || updatePending)refreshUpdate();},1500);

Object.assign(errors,{ble_disabled:t("w396"),ble_storage:t("w397"),ble_paused:t("w398"),update_ble_busy:t("w399")});
updatePhases.pause_ble=t("w400");
let bleInfo=null,blePolling=false;
async function refreshBle() {
  if(blePolling)return;blePolling=true;
  try {
    const b=await api('ble');bleInfo=b;
    const status=b.paused?t("w401"):!b.enabled?t("w402"):b.authenticated?t("w403"):b.connected?t("w404"):b.running?t("w405"):t("w406");
    $('ble-status').textContent=t("w407",b.name,status,b.bonds,b.error?' · '+b.error:'');
    $('ble-code').textContent=b.enabled?t("w408"):t("w409");
    $('ble-toggle').textContent=b.enabled?t("w175"):t("w410");
    $('ble-toggle').disabled=b.paused;
    $('ble-forget').disabled=!b.running || b.paused || b.forgetPending || !b.bonds;
    $('ble-memory').textContent=t("w411",Math.round(b.freeHeap/1024),Math.round(b.largestBlock/1024),Math.round(b.minimumHeap/1024));
  } catch(e) {$('ble-status').textContent=e.message;}finally{blePolling=false;}
}
$('ble-toggle').onclick=()=>action($('ble-toggle'),async()=>{if(!bleInfo)return;await api('ble',{enabled:!bleInfo.enabled});await refreshBle();});
$('ble-forget').onclick=()=>action($('ble-forget'),async()=>{if(confirm(t("w412"))){await api('ble',{forgetAll:true});await refreshBle();}});
setInterval(()=>{if(!$('tab-settings').hidden)refreshBle();},2000);
function openBluetoothLink() { if(state && location.hash==='#bluetooth') { showTab('settings');$('ble-panel').scrollIntoView(); } }
addEventListener('hashchange',openBluetoothLink);
openBluetoothLink();

function renderTimers() {
  const select=$('timer-target'),previous=select.value;
  select.replaceChildren(...targetOptions().filter(t=>t.id!=='display').map(t=>new Option(t.name,t.id)));
  select.value=[...select.options].some(o=>o.value===previous)?previous:'all';
  const list=$('timer-list');list.replaceChildren();
  for(const timer of state.timers||[])list.append(node('p',`${lightName(timer.id)} · ${timer.seconds?`${Math.floor(timer.seconds/60)} min ${timer.seconds%60} s`:t("w413")}`));
  if(!state.timers?.length)list.append(node('p',t("w414"),'hint'));
}
$('timer-form').onsubmit=e=>{e.preventDefault();const minutes=Number($('timer-minutes').value);if(!Number.isInteger(minutes)||minutes<1||minutes>1440)return toast(t("timer_range"));action(e.submitter,async()=>{await api('timer',{target:$('timer-target').value,seconds:minutes*60});toast(t("w415"));await refresh();});};
$('timer-cancel').onclick=()=>action($('timer-cancel'),async()=>{await api('timer',{target:$('timer-target').value,seconds:0});await refresh();});
Object.assign(errors,{invalid_timer:t("w416"),timer_requires_bulb:t("w417"),arrival_storage_failed:t("w418")});
