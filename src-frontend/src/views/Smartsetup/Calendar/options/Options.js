import React,{Component} from 'react';
import OptionItem from './OptionItem'

class Options extends Component{
	
	state = {
		options : ["Option 1"],
		colors:this.props.colors ? this.props.colors : [],
		isOnly:true
	}

	componentWillReceiveProps = (nextProps) => {
		//console.log(nextProps)
		//console.log(this.props)
        if(nextProps.value !== this.props.value){
        	let bIsOnly = false;
			if(!Array.isArray(nextProps.value)){
				nextProps.value = ['Option 1'];
			}
			if(nextProps.value.length === 1){
				bIsOnly = true;
			}
            this.setState({
            	isOnly:bIsOnly,
            	options:nextProps.value
            });
        }
    }

	componentDidMount = () =>{
		//console.log(this.props)
		let bIsOnly = false;
		if(!Array.isArray(this.props.value)){
			this.props.value = ['Option 1'];
		}
		if(this.props.value.length === 1){
			bIsOnly = true;
		}
		

		this.setState({
			isOnly:bIsOnly,
			options:this.props.value,
		})
	}

	handleChange = (p_val,p_ind) => {
		this.setState(prevState => {
			let aTempArr = prevState.options;

			aTempArr[p_ind] = p_val; 
			
			if(this.props.onChange){
			 	this.props.onChange(aTempArr,{name:this.props.name,lang:this.props.lang});
			}

			return{
				options:aTempArr
			}
		});
	}


	handleAddEvent = (e) =>{
		e.preventDefault();
		e.stopPropagation();
		this.setState(prevState => {
			//console.log(prevState)
			let aTempArr = prevState.options,
				nIndex = aTempArr.length,
				sVal =  "Option "+nIndex;

			aTempArr.push(sVal);
			if(this.props.onChange){
			 	this.props.onChange(aTempArr,{name:this.props.name,lang:this.props.lang},prevState.colors);
			}
			return{
				options:aTempArr,
				isOnly: aTempArr.length === 1
			}
		})
	}

	changeColorHandler = (p_val,p_ind) => {
		//console.log(p_val)
		//console.log(p_ind)
		this.setState(prevState => {
			let tempArray = prevState.colors;
			tempArray[p_ind] = p_val;

			if(this.props.onChange){
				this.props.onChange(prevState.options,{name:this.props.name,lang:this.props.lang},tempArray);
		   }
			return{
				colors:tempArray
			}
		})

		

	}

		handleDeleteOption = (p_ind) => {
		this.setState(prevState => {
			let aTempArr = prevState.options;
			aTempArr.splice(p_ind , 1);
			
			if(this.props.onChange){
			 	this.props.onChange(aTempArr,{name:this.props.name,lang:this.props.lang});
			}	
			return{
				options:aTempArr,
				isOnly: aTempArr.length === 1
			}
		})
	}
	
	getOptionsDOM = () => {
		return this.state.options.map((val,ind) => {
			//console.log(val)
			//console.log(ind)
			return(
				<OptionItem 
					value={this.state.options[ind]}
					key={ind}
					index={ind}
					color={this.props.colors[ind]}
					deleteOption = {this.handleDeleteOption}
					changeHandler = {this.handleChange}
					changeColorHandler = {this.changeColorHandler}
					isOnly = {this.state.isOnly}
				/>
			)
		});
	}

	render(){
		return(
			<div>
				{this.getOptionsDOM()}
				<button className="btn btn-primary btn-sm" onClick={this.handleAddEvent}
					title="Add Nominals"
				>
                    <i className="fa fa-plus"></i>
                </button>
			</div>
		);
	}
}

export default Options;