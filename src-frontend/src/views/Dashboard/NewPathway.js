import React, { useEffect, useState } from 'react'
import Tree from 'react-d3-tree';
import myData from './data.json';


function NewPathway() {

    const [click,setclick]= useState(false)
    const [prevpath,setprevpath] = useState(3)
    const [prevchild,setprevchild] = useState(0)
    const [nodedepth,setnodedepth] = useState(1)
    useEffect(()=>{
        const element = document.getElementsByClassName("rd3t-link");
        console.log("ele",element)
        for (var i in element){
            if(i<3){
                element[i].setAttribute("style","opacity: 0;")
            }
        }
    },[])

    function reRenderNode(n,e){
        
        
        setTimeout(() => {
            const textdiv = document.getElementsByClassName("node__branch")            
                for (var i in textdiv){
                    if(textdiv[i].innerHTML){
        
                        var title = textdiv[i].children[1].children[0]
                        if(title.innerHTML){
            
                            title.setAttribute("x","-40")
                            title.setAttribute("text-anchor","end")
                        }
        
                        var desc = textdiv[i].children[1].children[1]
                        var descchild= desc.children[0]
                        if(descchild.innerHTML.split(":").length>1){
        
                            var desctxt = descchild.innerHTML.split(":")[1]
                            descchild.innerHTML=desctxt
                            descchild.setAttribute("x","10")
                            descchild.setAttribute("text-anchor","end")
                            descchild.setAttribute("dy","0.2em")
                            // console.log("ele",descchild.innerHTML.split(":"))
                        }
        
        
                    }
                }
            
    
            const textdiv1 = document.getElementsByClassName("node__leaf")
            for (var i in textdiv1){
                if(textdiv1[i].innerHTML){
                    var desc = textdiv1[i].children[1].children[1]
                    var descchild= desc.children[0]
    
                    if(descchild.innerHTML.split(":").length>1){
    
                        var desctxt = descchild.innerHTML.split(":")[1]
                        descchild.innerHTML=desctxt
                        descchild.setAttribute("x","10")
                        descchild.setAttribute("text-anchor","end")
                        descchild.setAttribute("dy","0.2em")
                        console.log("ele",descchild.innerHTML)
                    }
                }
            }

            if(n.data.children.length>0){

                var child = n.data.children
                var paths = document.getElementsByTagName("path")
                var pathlen=prevpath

                if(n.depth>nodedepth)
                {
                    child.map((c,i)=>{
                        var stroke=(c.size/100)*child.length==0?0.1:(c.size/100)*child.length
                        paths[pathlen+(i)].setAttribute("style","opacity: 1;stroke-width:"+(stroke+0.5))
                    })
                    setprevpath(prevpath+child.length)
                    setprevchild(child.length)
                    setnodedepth(n.depth)
                }
                else if(n.depth<nodedepth){
                    pathlen=pathlen-prevchild-child.length
                    child.map((c,i)=>{
                        var stroke=(c.size/100)*child.length==0?0.1:((c.size/100)*child.length)
                        paths[pathlen+(i)].setAttribute("style","opacity: 1;stroke-width:"+(stroke+0.5))
                    }) 
                    setprevpath(pathlen-prevchild-child.length)
                    setprevchild(child.length)
                    setnodedepth(n.depth)
                }
                else if(n.depth==nodedepth){
                    
                        pathlen=pathlen-prevchild
                        child.map((c,i)=>{
                            var stroke=(c.size/100)*child.length==0?0.1:(c.size/100)*child.length
                            paths[pathlen+(i)].setAttribute("style","opacity: 1;stroke-width:"+(stroke+0.5))
                        })
                        setprevpath(pathlen+child.length)
                        setprevchild(child.length)
                        setnodedepth(n.depth)
                    
                }

                // child.map((c,i)=>{
                //     var stroke=(c.size/100)*child.length==0?0.1:(c.size/100)*child.length
                //     paths[prevpath+(i)].setAttribute("style","opacity: 1;stroke-width:"+stroke)
                // })
    
                // setprevpath(prevpath+child.length)
                // setprevchild(child.length)
                console.log("clicked",n,e,paths,child,prevpath,prevchild,nodedepth)

            }
        }, 3000);        
    }

  return (
    <>
        <div className="iFrameClass">
            {/* <iframe className="frame" src="https://apps.duredemos.com/demos/treemap/" width="100%" height="600" title="Dashboard" frameBorder="0"></iframe> */}
            <div className='pathtree'>
            <Tree data={myData}
            rootNodeClassName="node__root"
            branchNodeClassName="node__branch"
            leafNodeClassName="node__leaf"
            initialDepth={1}
            shouldCollapseNeighborNodes={false}
            depthFactor={250}
            zoomable={false}
            onNodeClick={(n,e)=>reRenderNode(n,e)}
            />
            </div>

        </div>
    </>
  )
}

export default NewPathway