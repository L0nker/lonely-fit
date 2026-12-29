#!/usr/bin/env python3
"""Create 18 missing exercise loops with a consistent faceless 3D gray mannequin."""
import math, os, re, unicodedata, tempfile
from pathlib import Path
import numpy as np
from PIL import Image
import vtk

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'app/src/main/assets/exercise_media/offline/gifs'
OUT.mkdir(parents=True,exist_ok=True)
SIZE=420
DURATION=180
GRAY=(0.78,0.81,0.86)


def slug(v):
    s=unicodedata.normalize('NFD',v)
    s=''.join(c for c in s if unicodedata.category(c)!='Mn')
    return re.sub(r'-+','-',re.sub(r'[^a-z0-9]+','-',s.lower())).strip('-')

def V(x,y,z): return np.array([float(x),float(y),float(z)],dtype=float)
def mid(a,b): return (a+b)/2

def base_pose():
    return {
      'head':V(0,0,3.55),'neck':V(0,0,3.18),
      'shL':V(-.34,0,3.00),'shR':V(.34,0,3.00),
      'hipL':V(-.22,0,1.58),'hipR':V(.22,0,1.58),
      'elL':V(-.62,0,2.43),'haL':V(-.66,0,1.94),
      'elR':V(.62,0,2.43),'haR':V(.66,0,1.94),
      'knL':V(-.29,0,.86),'anL':V(-.32,0,.13),
      'knR':V(.29,0,.86),'anR':V(.32,0,.13),
    }

def setp(p,k,x,y,z): p[k]=V(x,y,z)

def actor_from_source(source, color, spec=.35, power=32, opacity=1.0):
    mapper=vtk.vtkPolyDataMapper(); mapper.SetInputConnection(source.GetOutputPort())
    actor=vtk.vtkActor(); actor.SetMapper(mapper)
    prop=actor.GetProperty(); prop.SetColor(*color); prop.SetSpecular(spec); prop.SetSpecularPower(power); prop.SetInterpolationToPhong(); prop.SetOpacity(opacity)
    return actor

def sphere_actor(center, scale, color=GRAY, spec=.42):
    src=vtk.vtkSphereSource(); src.SetCenter(0,0,0); src.SetRadius(1); src.SetThetaResolution(40); src.SetPhiResolution(32)
    a=actor_from_source(src,color,spec,42); a.SetPosition(*center); a.SetScale(*scale); return a

def tube_actor(a,b,radius,color=GRAY):
    line=vtk.vtkLineSource(); line.SetPoint1(*a); line.SetPoint2(*b)
    tube=vtk.vtkTubeFilter(); tube.SetInputConnection(line.GetOutputPort()); tube.SetRadius(radius); tube.SetNumberOfSides(24); tube.CappingOn()
    return actor_from_source(tube,color,.38,40)

def ellipsoid_between(a,b,scale_xy,color=GRAY):
    a=np.array(a,dtype=float); b=np.array(b,dtype=float); direction=b-a
    length=float(np.linalg.norm(direction)); unit=direction/(length+1e-9)
    actor=sphere_actor((a+b)/2,(scale_xy[0],scale_xy[1],length/2+0.10),color,.42)
    z=np.array([0.0,0.0,1.0]); axis=np.cross(z,unit); norm=np.linalg.norm(axis)
    if norm>1e-6:
        axis=axis/norm; angle=math.degrees(math.acos(max(-1,min(1,float(np.dot(z,unit))))))
        actor.RotateWXYZ(angle,*axis)
    elif unit[2]<0: actor.RotateWXYZ(180,1,0,0)
    return actor

def box_actor(center, dims, color=(.05,.07,.10), spec=.18):
    src=vtk.vtkCubeSource(); src.SetCenter(*center); src.SetXLength(dims[0]); src.SetYLength(dims[1]); src.SetZLength(dims[2])
    return actor_from_source(src,color,spec,20)

def cylinder_between(a,b,radius,color=(.08,.10,.14)):
    return tube_actor(a,b,radius,color)

def add_bench(r, center=V(.55,0,1.0), length=1.8, height=.18):
    r.AddActor(box_actor((center[0],center[1],center[2]),(length,.55,height),(.035,.045,.065),.25))
    for x in (center[0]-length*.32,center[0]+length*.32):
        r.AddActor(cylinder_between(V(x,0,.05),V(x,0,center[2]-.08),.045,(.12,.15,.19)))

def add_dumbbell(r, center, axis=V(1,0,0), scale=1):
    a=np.array(center); axis=np.array(axis,dtype=float); axis=axis/(np.linalg.norm(axis)+1e-9)
    r.AddActor(cylinder_between(a-axis*.18*scale,a+axis*.18*scale,.035*scale,(.42,.46,.52)))
    for sign in (-1,1):
        r.AddActor(sphere_actor(a+axis*sign*.20*scale,(.11*scale,.11*scale,.17*scale),(.035,.045,.065),.35))

def add_backpack(r, center, scale=1):
    c=np.array(center)
    r.AddActor(box_actor(c,(.43*scale,.22*scale,.52*scale),(.035,.05,.08),.25))
    # front panel and curved strap detail
    r.AddActor(box_actor(c+V(0,-.116*scale,0),(.29*scale,.018*scale,.30*scale),(.08,.12,.17),.3))
    r.AddActor(tube_actor(c+V(-.15*scale,-.12*scale,.22*scale),c+V(-.11*scale,-.12*scale,-.18*scale),.018*scale,(.34,.40,.48)))

def add_bottle(r, center, scale=1):
    c=np.array(center)
    r.AddActor(sphere_actor(c,(.075*scale,.075*scale,.18*scale),(.17,.26,.34),.3))
    r.AddActor(cylinder_between(c+V(0,0,.18*scale),c+V(0,0,.23*scale),.035*scale,(.65,.72,.78)))

def add_cable_machine(r,x=1.75,y=0):
    r.AddActor(box_actor((x,y,1.8),(.12,.22,3.55),(.07,.09,.13),.2))
    r.AddActor(box_actor((x,y,3.62),(.34,.30,.10),(.14,.18,.22),.25))
    r.AddActor(box_actor((x,y,.06),(.36,.34,.12),(.12,.15,.19),.2))
    for z in np.arange(.45,3.25,.35):
        r.AddActor(sphere_actor((x-.04,y-.13,z),(.045,.035,.045),(.12,.16,.21),.2))

def add_floor(r):
    r.AddActor(box_actor((0,0,-.08),(8,8,.12),(.018,.024,.035),.08))

def make_renderer(pose, name, t, camera_mode='front'):
    r=vtk.vtkRenderer(); r.SetBackground(.012,.018,.030); r.SetBackground2(.045,.060,.085); r.GradientBackgroundOn()
    add_floor(r)
    # soft key and blue rim lighting
    key=vtk.vtkLight(); key.SetLightTypeToSceneLight(); key.SetPosition(-3,-5,7); key.SetFocalPoint(0,0,1.8); key.SetColor(1.0,.98,.94); key.SetIntensity(1.05); r.AddLight(key)
    rim=vtk.vtkLight(); rim.SetLightTypeToSceneLight(); rim.SetPosition(3,2,5); rim.SetFocalPoint(0,0,1.8); rim.SetColor(.24,.48,.95); rim.SetIntensity(.75); r.AddLight(rim)
    fill=vtk.vtkLight(); fill.SetLightTypeToSceneLight(); fill.SetPosition(4,-4,2); fill.SetFocalPoint(0,0,1.6); fill.SetColor(.55,.66,.82); fill.SetIntensity(.30); r.AddLight(fill)

    # Props are drawn behind the mannequin.
    if name in ('pullover com mochila','remada com mochila apoiada','rosca concentrada com mochila','puxada neutra','retracao escapular na polia'):
        add_bench(r, V(.25,0,1.0), 2.0)
    if name=='puxada neutra': add_cable_machine(r,1.65,0)
    if name=='crucifixo inverso na polia' or name=='elevacao em y na polia' or name=='retracao escapular na polia':
        add_cable_machine(r,-1.65,0); add_cable_machine(r,1.65,0)
    if name=='bicicleta ergometrica':
        # stationary bike frame, flywheel, seat and handlebars
        r.AddActor(sphere_actor((-.85,0,.68),(.58,.12,.58),(.07,.10,.15),.3))
        r.AddActor(tube_actor(V(-.85,0,.68),V(.15,0,1.0),.045,(.20,.25,.32)))
        r.AddActor(tube_actor(V(.15,0,1.0),V(.68,0,.65),.045,(.20,.25,.32)))
        r.AddActor(box_actor((-.05,0,1.42),(.50,.24,.10),(.04,.06,.09),.2))
        r.AddActor(tube_actor(V(.48,0,1.25),V(.78,0,2.1),.035,(.22,.28,.35)))
        r.AddActor(box_actor((.78,0,2.1),(.52,.12,.10),(.08,.11,.15),.2))
    # band lines/cables, subtle blue / orange accents
    if name=='abertura escapular com miniband' or name=='crucifixo inverso com miniband':
        r.AddActor(tube_actor(pose['haL'],pose['haR'],.018,(.95,.38,.12)))
    if name=='crucifixo inverso na polia' or name=='elevacao em y na polia' or name=='retracao escapular na polia' or name=='puxada neutra':
        for hand in (pose['haL'],pose['haR']):
            r.AddActor(tube_actor(hand,V(1.65 if hand[0]>0 else -1.65,0,3.25),.012,(.65,.72,.80)))

    # 3D mannequin: smooth, featureless head; sculpted gray torso; black shorts.
    # Far-side limbs first.
    r.AddActor(tube_actor(pose['hipL'],pose['knL'],.145,(.69,.73,.79)))
    r.AddActor(tube_actor(pose['knL'],pose['anL'],.105,(.76,.79,.84)))
    r.AddActor(tube_actor(pose['shL'],pose['elL'],.105,(.73,.77,.83)))
    r.AddActor(tube_actor(pose['elL'],pose['haL'],.078,(.78,.82,.87)))
    # Rounded, aligned torso and fitted shorts.
    shoulder=mid(pose['shL'],pose['shR']); hips=mid(pose['hipL'],pose['hipR'])
    r.AddActor(ellipsoid_between(shoulder,hips,(.42,.27),(.77,.81,.87)))
    r.AddActor(sphere_actor(shoulder,(.31,.22,.20),(.79,.83,.89),.42))
    r.AddActor(sphere_actor(hips+V(0,0,-.03),(.31,.23,.24),(.70,.75,.82),.30))
    # Subtle pectoral relief blends into the torso instead of showing hard joints.
    r.AddActor(sphere_actor(shoulder+V(-.13,-.13,-.10),(.15,.08,.13),(.80,.84,.89),.35))
    r.AddActor(sphere_actor(shoulder+V(.13,-.13,-.10),(.15,.08,.13),(.80,.84,.89),.35))
    # Waistband plus two short legs create an actual pair of black training shorts.
    r.AddActor(sphere_actor(hips+V(0,0,-.07),(.38,.27,.20),(.022,.031,.050),.22))
    r.AddActor(tube_actor(pose['hipL'],mid(pose['hipL'],pose['knL']),.17,(.025,.035,.055)))
    r.AddActor(tube_actor(pose['hipR'],mid(pose['hipR'],pose['knR']),.17,(.025,.035,.055)))
    r.AddActor(tube_actor(pose['hipR'],pose['knR'],.155,(.75,.79,.84)))
    r.AddActor(tube_actor(pose['knR'],pose['anR'],.112,(.80,.83,.88)))
    # near arm
    r.AddActor(tube_actor(pose['shR'],pose['elR'],.115,(.79,.82,.87)))
    r.AddActor(tube_actor(pose['elR'],pose['haR'],.082,(.82,.85,.89)))
    # elbow/knee/shoulder/hip joint caps blend into the limbs; no face details
    for key,scale in [('elL',(.075,.075,.075)),('elR',(.078,.075,.078)),('knL',(.105,.10,.105)),('knR',(.108,.10,.108))]:
        r.AddActor(sphere_actor(pose[key],scale,(.77,.81,.86),.34))
    r.AddActor(tube_actor(pose['neck'],pose['head']+V(0,0,-.20),.11,(.78,.82,.87)))
    r.AddActor(sphere_actor(pose['head'],(.23,.22,.29),(.82,.85,.90),.52))
    # hands and shoes
    for key in ('haL','haR'): r.AddActor(sphere_actor(pose[key],(.085,.075,.10),(.80,.84,.89),.38))
    for key in ('anL','anR'):
        c=pose[key]
        r.AddActor(sphere_actor(c+V(.06,-.035,-.045),(.20,.12,.095),(.025,.035,.055),.25))
        r.AddActor(sphere_actor(c+V(.06,-.10,-.04),(.18,.04,.025),(.60,.68,.78),.2))
    # accessories attached to hand/back
    if name in ('stiff com mochila','remada unilateral com mochila','pullover com mochila','rosca concentrada com mochila','remada com mochila apoiada'):
        target = pose['haR'] if name!='pullover com mochila' else pose['haL']
        c=target+V(0,-.12,0)
        r.AddActor(box_actor(c,(.32,.20,.40),(.025,.04,.065),.28))
        r.AddActor(tube_actor(c+V(-.10,-.12,.16),c+V(-.08,-.12,-.16),.016,(.35,.42,.52)))
    if name=='desenvolvimento com garrafas':
        for hand in (pose['haL'],pose['haR']):
            r.AddActor(sphere_actor(hand+V(0,0,.12),(.07,.07,.17),(.15,.23,.31),.3))
            r.AddActor(cylinder_between(hand+V(0,0,.28),hand+V(0,0,.32),.035,(.65,.72,.79)))
    if name=='crucifixo inverso com halteres':
        for hand in (pose['haL'],pose['haR']):
            r.AddActor(sphere_actor(hand+V(0,0,-.04),(.15,.09,.10),(.04,.05,.075),.3))

    cam=vtk.vtkCamera(); cam.SetFocalPoint(0,0,1.8)
    if camera_mode=='side': cam.SetPosition(4,-8,2.8)
    elif camera_mode=='wide': cam.SetPosition(0,-10,2.7)
    else: cam.SetPosition(3.2,-8.5,3.05)
    cam.SetViewUp(0,0,1); cam.ParallelProjectionOn(); cam.SetParallelScale(2.20); r.SetActiveCamera(cam)
    r.ResetCameraClippingRange()
    return r

def pose_for(name, progress, phase):
    p=base_pose()
    a=progress
    camera='front'
    if name=='prancha':
        camera='side'
        p.update({'head':V(1.63,0,1.22),'neck':V(1.34,0,1.22),'shL':V(1.10,0,1.20),'shR':V(1.10,0,1.24),
                  'hipL':V(-.25,0,1.12),'hipR':V(-.25,0,1.16),'elL':V(1.10,0,.78),'elR':V(1.22,0,.78),
                  'haL':V(1.40,0,.78),'haR':V(1.48,0,.78),'knL':V(-1.0,0,1.07),'knR':V(-1.0,0,1.12),
                  'anL':V(-1.62,0,.90),'anR':V(-1.62,0,.96)})
        p['head']+=V(0,0,.015*math.sin(phase))
        return p,camera
    if name in ('afundo','avanco alternado'):
        side=1 if (name=='afundo' or phase<math.pi) else -1
        p['hipL']+=V(0,0,-.16*a); p['hipR']+=V(0,0,-.16*a)
        if side==1:
            p['knL']=V(-.58-.20*a,0,.72-.08*a); p['anL']=V(-.92-.25*a,0,.12)
            p['knR']=V(.34+.05*a,0,.70-.02*a); p['anR']=V(.52+.08*a,0,.12)
        else:
            p['knR']=V(.58+.20*a,0,.72-.08*a); p['anR']=V(.92+.25*a,0,.12)
            p['knL']=V(-.34-.05*a,0,.70-.02*a); p['anL']=V(-.52-.08*a,0,.12)
        return p,camera
    if name=='stiff com mochila':
        camera='side'
        p['head']=V(.55*a,0,3.52-.55*a); p['neck']=V(.42*a,0,3.18-.42*a)
        p['shL']=V(-.30+.45*a,0,3.0-.40*a); p['shR']=V(.32+.45*a,0,3.0-.40*a)
        p['elL']=V(-.1+.55*a,0,2.42-.48*a); p['haL']=V(-.15+.58*a,0,1.92-.45*a)
        p['elR']=V(.5+.55*a,0,2.42-.48*a); p['haR']=V(.55+.58*a,0,1.92-.45*a)
        return p,camera
    if name=='remada unilateral com mochila':
        camera='side'; p['head']=V(.45,0,3.25); p['neck']=V(.33,0,2.95)
        p['shL']=V(-.02,0,2.9); p['shR']=V(.5,0,2.9); p['hipL']=V(-.35,0,1.6); p['hipR']=V(.05,0,1.6)
        p['elL']=V(-.25,0,2.2); p['haL']=V(-.55,0,1.55)
        p['elR']=V(.75+.15*a,0,2.35+.20*a); p['haR']=V(.75+.22*a,0,1.70+.45*a)
        p['knL']=V(-.40,0,.84); p['knR']=V(.15,0,.84); p['anL']=V(-.55,0,.13); p['anR']=V(.25,0,.13)
        return p,camera
    if name=='pullover com mochila':
        camera='side'
        p['head']=V(1.55,0,1.15); p['neck']=V(1.25,0,1.15); p['shL']=V(1.0,0,1.14); p['shR']=V(1.0,0,1.20)
        p['hipL']=V(-.55,0,1.15); p['hipR']=V(-.55,0,1.21); p['knL']=V(-.95,0,1.65); p['knR']=V(-.95,0,1.70)
        p['anL']=V(-.55,0,2.15); p['anR']=V(-.55,0,2.20)
        p['elL']=V(1.05-1.35*a,0,1.58+.40*a); p['elR']=V(.95-1.35*a,0,1.63+.40*a)
        p['haL']=V(.60-2.05*a,0,1.75+.55*a); p['haR']=V(.52-2.05*a,0,1.80+.55*a)
        return p,camera
    if name=='mobilidade de quadril':
        p['knR']=V(.40+.55*a,0,1.0+.45*a); p['anR']=V(.50+.60*a,0,1.12+.30*a)
        p['elL']=V(-.58,0,2.45); p['haL']=V(-.64,0,2.12); p['elR']=V(.58,0,2.45); p['haR']=V(.64,0,2.12)
        return p,camera
    if name=='bicicleta ergometrica':
        camera='side'
        phase=phase
        p['head']=V(.30,0,2.55); p['neck']=V(.28,0,2.28); p['shL']=V(.0,0,2.25); p['shR']=V(.36,0,2.26)
        p['hipL']=V(-.35,0,1.42); p['hipR']=V(-.02,0,1.43)
        p['elL']=V(.45,0,2.0); p['haL']=V(.82,0,2.20); p['elR']=V(.55,0,2.0); p['haR']=V(.90,0,2.20)
        crank=V(-.45+.52*math.cos(phase),0,.70+.52*math.sin(phase))
        crank2=V(-.45+.52*math.cos(phase+math.pi),0,.70+.52*math.sin(phase+math.pi))
        p['knL']=mid(p['hipL'],crank); p['anL']=crank; p['knR']=mid(p['hipR'],crank2); p['anR']=crank2
        return p,camera
    if name=='rosca concentrada com mochila':
        camera='side'; p['head']=V(.18,0,2.72); p['neck']=V(.16,0,2.45); p['shL']=V(-.14,0,2.45); p['shR']=V(.28,0,2.45)
        p['hipL']=V(-.22,0,1.55); p['hipR']=V(.22,0,1.55); p['knL']=V(-.68,0,.75); p['knR']=V(.62,0,.75)
        p['anL']=V(-.85,0,.13); p['anR']=V(.84,0,.13)
        p['elR']=V(.45,0,1.18); p['haR']=V(.42,0,1.15+.72*a); p['elL']=V(-.15,0,2.08); p['haL']=V(-.45,0,1.35)
        return p,camera
    if name=='desenvolvimento com garrafas':
        p['elL']=V(-.56,0,2.64+.20*a); p['haL']=V(-.58,0,2.35+.75*a)
        p['elR']=V(.56,0,2.64+.20*a); p['haR']=V(.58,0,2.35+.75*a)
        return p,camera
    if name=='puxada neutra':
        camera='side'; p['head']=V(.0,0,2.70); p['neck']=V(.0,0,2.43); p['shL']=V(-.30,0,2.45); p['shR']=V(.30,0,2.45)
        p['hipL']=V(-.24,0,1.35); p['hipR']=V(.20,0,1.35); p['knL']=V(-.45,0,.72); p['knR']=V(.44,0,.72); p['anL']=V(-.72,0,.12); p['anR']=V(.72,0,.12)
        p['elL']=V(-.45,0,2.25-.62*a); p['haL']=V(-.48,0,3.15-.90*a)
        p['elR']=V(.45,0,2.25-.62*a); p['haR']=V(.48,0,3.15-.90*a)
        return p,camera
    if name=='remada com mochila apoiada':
        camera='side'; p['head']=V(.95,0,2.35); p['neck']=V(.70,0,2.20); p['shL']=V(.62,0,2.15); p['shR']=V(.90,0,2.18)
        p['hipL']=V(-.30,0,1.75); p['hipR']=V(-.05,0,1.75); p['knL']=V(-.60,0,.90); p['knR']=V(-.30,0,.90); p['anL']=V(-.80,0,.12); p['anR']=V(-.10,0,.12)
        p['elL']=V(.55,0,1.75); p['haL']=V(.45,0,1.18+.48*a); p['elR']=V(1.0,0,1.75); p['haR']=V(.98,0,1.18+.48*a)
        return p,camera
    if name=='crucifixo inverso na polia':
        p['elL']=V(-.48-.42*a,0,2.55); p['haL']=V(-.58-.72*a,0,2.55)
        p['elR']=V(.48+.42*a,0,2.55); p['haR']=V(.58+.72*a,0,2.55)
        return p,camera
    if name=='crucifixo inverso com halteres':
        p['head']=V(.38,0,3.1-.35); p['neck']=V(.30,0,2.86); p['shL']=V(-.02,0,2.87); p['shR']=V(.54,0,2.87)
        p['hipL']=V(-.28,0,1.60); p['hipR']=V(.18,0,1.60)
        p['elL']=V(-.42-.30*a,0,2.40+.35*a); p['haL']=V(-.55-.55*a,0,2.18+.50*a)
        p['elR']=V(.85+.30*a,0,2.40+.35*a); p['haR']=V(1.00+.55*a,0,2.18+.50*a)
        return p,camera
    if name=='elevacao em y na polia':
        p['elL']=V(-.50-.18*a,0,2.55+.35*a); p['haL']=V(-.55-.30*a,0,2.40+.78*a)
        p['elR']=V(.50+.18*a,0,2.55+.35*a); p['haR']=V(.55+.30*a,0,2.40+.78*a)
        return p,camera
    if name=='retracao escapular na polia':
        camera='side'; p['head']=V(.08,0,2.7); p['neck']=V(.08,0,2.45); p['shL']=V(-.20,0,2.44); p['shR']=V(.22,0,2.44)
        p['hipL']=V(-.20,0,1.35); p['hipR']=V(.20,0,1.35); p['knL']=V(-.50,0,.72); p['knR']=V(.52,0,.72); p['anL']=V(-.72,0,.12); p['anR']=V(.72,0,.12)
        p['elL']=V(-.55+.25*a,0,1.98); p['haL']=V(-.88+.30*a,0,1.98)
        p['elR']=V(.45-.25*a,0,1.98); p['haR']=V(.80-.30*a,0,1.98)
        return p,camera
    if name=='abertura escapular com miniband':
        p['elL']=V(-.58-.45*a,0,2.60); p['haL']=V(-.62-.72*a,0,2.60)
        p['elR']=V(.58+.45*a,0,2.60); p['haR']=V(.62+.72*a,0,2.60)
        return p,camera
    if name=='crucifixo inverso com miniband':
        p['head']=V(.38,0,3.1-.35); p['neck']=V(.30,0,2.86); p['shL']=V(-.02,0,2.87); p['shR']=V(.54,0,2.87)
        p['hipL']=V(-.28,0,1.60); p['hipR']=V(.18,0,1.60)
        p['elL']=V(-.42-.30*a,0,2.40+.35*a); p['haL']=V(-.55-.55*a,0,2.18+.50*a)
        p['elR']=V(.85+.30*a,0,2.40+.35*a); p['haR']=V(1.00+.55*a,0,2.18+.50*a)
        return p,camera
    return p,camera

def render(name, frame):
    phase=2*math.pi*frame/8
    progress=(1-math.cos(phase))/2
    pose,camera=pose_for(name,progress,phase)
    r=make_renderer(pose,name,progress,camera)
    win=vtk.vtkRenderWindow(); win.SetOffScreenRendering(1); win.SetSize(SIZE,SIZE); win.AddRenderer(r); win.SetMultiSamples(0); win.Render()
    capture=vtk.vtkWindowToImageFilter(); capture.SetInput(win); capture.SetInputBufferTypeToRGB(); capture.ReadFrontBufferOff(); capture.Update()
    writer=vtk.vtkPNGWriter(); writer.SetWriteToMemory(1); writer.SetInputConnection(capture.GetOutputPort()); writer.Write()
    data=writer.GetResult(); image=Image.open(__import__('io').BytesIO(bytes(data))).convert('RGB')
    win.Finalize()
    return image

EXERCISES=[
 'prancha','afundo','avanco alternado','stiff com mochila','remada unilateral com mochila','pullover com mochila',
 'mobilidade de quadril','bicicleta ergometrica','rosca concentrada com mochila','desenvolvimento com garrafas',
 'puxada neutra','remada com mochila apoiada','crucifixo inverso na polia','crucifixo inverso com halteres',
 'elevacao em y na polia','retracao escapular na polia','abertura escapular com miniband','crucifixo inverso com miniband'
]
for name in EXERCISES:
    frames=[]
    for i in range(9):
        im=render(name,i).convert('P',palette=Image.Palette.ADAPTIVE,colors=192)
        frames.append(im)
    dest=OUT/(slug(name)+'.gif')
    frames[0].save(dest,save_all=True,append_images=frames[1:],duration=DURATION,loop=0,optimize=True,disposal=2)
    print(f'{name}: {dest.name} {dest.stat().st_size//1024} KB')
