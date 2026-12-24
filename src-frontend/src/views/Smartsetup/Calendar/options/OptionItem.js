import React,{Component} from 'react';
import { ChromePicker  } from 'react-color';
import reactCSS from 'reactcss';
import InputComponent from '../../../../components/Custom/InputComponent';
class OptionItem extends Component{


	constructor(props) {
		//console.log(props)
		super(props);
		this.state = {
			value : this.props.value,
			colorPicker:false,
			colors:this.props.color
		};
		 
	  }

	

	handleChange = (e) => {
		//console.log()
		let {value} = e.target;
		this.setState({value});
		this.props.changeHandler(value,this.props.index);
	}

	handleBlur = (e) => {
		let {value} = e.target,
			nIndex = this.props.index + 1;
		if(!value){
			value = "Option "+nIndex;
		}
		this.props.changeHandler(value,this.props.index);
		this.setState({value});
	}

	handleDelete = (e) => {
		e.preventDefault();
		e.stopPropagation();
		this.props.deleteOption(this.props.index)
	}

	componentWillReceiveProps = (nextProps) => {
		//console.log(nextProps)
		//console.log(this.props)
        if(nextProps.value !== this.props.value){
            this.setState({value:nextProps.value});
        }
		

		if(nextProps.color !== this.props.color){
            this.setState({color:nextProps.color});
        }
		
    }

	updatedColor = (e) => {
		//console.log(e)
		var color = e.hex
		this.setState({colors:e.hex})
		this.props.changeColorHandler(color,this.props.index);
	}

	render(){
		//console.log(this.state.colors)
		return(
			<div className="input-group">
				<InputComponent type="text" 
		            className="form-control"
		            onBlur={this.handleBlur}
		            onFocus = {e => e.target.select()}
		            onChange = {this.handleChange}
		            value = {this.state.value}
		        />

				<InputComponent type="text" 
		            className="form-control"
		            value = {this.state.colors}
		        />
				 <button onClick={() => this.setState({colorPicker	: !this.state.colorPicker})} style={{color:'black'}}>
                                    {this.state.colorPicker ? 'Close color picker ' : 'Pick a color'}
                                </button>
                                    {
                                        this.state.colorPicker && (<ChromePicker color={this.state.colors} onChange={this.updatedColor } />)
                                    } 
		        <span className="input-group-prepend">
		        	{
		                !this.props.isOnly && 
		                <button className="input-group-text" 
		                	onClick={this.handleDelete}
		                	>
		                    <i className="fa fa-trash"></i>
		                </button>
		        	}
	        	</span>
			</div>
		);
	}
}

export default OptionItem;