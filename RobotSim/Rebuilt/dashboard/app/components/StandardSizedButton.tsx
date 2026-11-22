import { Button, styled } from "@mui/material";

export default styled(Button)({
    fontSize: 16,
    fontWeight: 'bolder',
    color: '#FFFFFF',
    padding: '6px 6px',
    width: '80px',
    height: '80px',
    lineHeight: 1.5,
    '&:focus': {
      borderColor: '#0063cc',
      // boxShadow: '0 0 0 0.2rem rgba(250,250,250, 1)',
      backgroundColor: '#20B2AA',
    },
});